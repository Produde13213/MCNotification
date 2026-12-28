package io.github.produde13213.mcnotification;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class MCNotification implements ModInitializer {
    public static final String MOD_ID = "mcnotification";

    // Accessed only from the server command thread.
    private static final Map<UUID, UUID> LAST_CONVERSATION = new HashMap<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            registerDirectMessage(dispatcher);
            registerReply(dispatcher);
        });
    }

    private static void registerDirectMessage(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        dispatcher.register(Commands.literal("dm")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(MCNotification::sendDirectMessage))));
    }

    private static void registerReply(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        dispatcher.register(Commands.literal("reply")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(MCNotification::reply)));
    }

    private static int sendDirectMessage(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer sender = context.getSource().getPlayerOrException();
        ServerPlayer recipient = EntityArgument.getPlayer(context, "player");
        String message = StringArgumentType.getString(context, "message").trim();

        if (message.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Message cannot be empty."));
            return 0;
        }

        if (sender.getUUID().equals(recipient.getUUID())) {
            context.getSource().sendFailure(Component.literal("You cannot message yourself."));
            return 0;
        }

        rememberConversation(sender, recipient);
        deliverMessage(sender, recipient, message);
        return 1;
    }

    private static int reply(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer sender = context.getSource().getPlayerOrException();
        String message = StringArgumentType.getString(context, "message").trim();

        if (message.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Message cannot be empty."));
            return 0;
        }

        UUID recipientId = LAST_CONVERSATION.get(sender.getUUID());
        if (recipientId == null) {
            context.getSource().sendFailure(Component.literal("You do not have a conversation to reply to yet."));
            return 0;
        }

        MinecraftServer server = context.getSource().getServer();
        ServerPlayer recipient = server.getPlayerList().getPlayer(recipientId);
        if (recipient == null) {
            context.getSource().sendFailure(Component.literal("That player is no longer online."));
            return 0;
        }

        rememberConversation(sender, recipient);
        deliverMessage(sender, recipient, message);
        return 1;
    }

    private static void rememberConversation(ServerPlayer first, ServerPlayer second) {
        LAST_CONVERSATION.put(first.getUUID(), second.getUUID());
        LAST_CONVERSATION.put(second.getUUID(), first.getUUID());
    }

    private static void deliverMessage(ServerPlayer sender, ServerPlayer recipient, String message) {
        String senderName = sender.getName().getString();
        String recipientName = recipient.getName().getString();

        // Action Bar is visible without opening chat and is sent entirely by the server.
        recipient.sendOverlayMessage(Component.literal(
                "§d✉ New message from §f" + senderName + " §8» §f" + message
        ));

        sender.sendSystemMessage(Component.literal(
                "§7[You → " + recipientName + "] §f" + message
        ));
    }
}
