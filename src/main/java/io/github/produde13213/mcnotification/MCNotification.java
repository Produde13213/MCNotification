package io.github.produde13213.mcnotification;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.ChatFormatting;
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
    private static final int MAX_MESSAGE_LENGTH = 160;

    // Accessed on the server thread only.
    private static final Map<UUID, UUID> LAST_CONVERSATION = new HashMap<>();

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            registerDirectMessage(dispatcher);
            registerReply(dispatcher);
        });

        // Avoid keeping stale reply targets after a player leaves.
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            UUID disconnectedId = handler.player.getUUID();
            LAST_CONVERSATION.remove(disconnectedId);
            LAST_CONVERSATION.entrySet().removeIf(
                    entry -> entry.getValue().equals(disconnectedId)
            );
        });
    }

    private static void registerDirectMessage(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dm")
                .then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("message", StringArgumentType.greedyString())
                                .executes(MCNotification::sendDirectMessage))));
    }

    private static void registerReply(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("reply")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(MCNotification::reply)));
    }

    private static int sendDirectMessage(CommandContext<CommandSourceStack> context)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer sender = context.getSource().getPlayerOrException();
        ServerPlayer recipient = EntityArgument.getPlayer(context, "player");
        String message = StringArgumentType.getString(context, "message").trim();

        if (!isValidMessage(context, message)) {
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

        if (!isValidMessage(context, message)) {
            return 0;
        }

        UUID recipientId = LAST_CONVERSATION.get(sender.getUUID());
        if (recipientId == null) {
            context.getSource().sendFailure(
                    Component.literal("No conversation yet. Use /dm <player> <message> first.")
            );
            return 0;
        }

        MinecraftServer server = context.getSource().getServer();
        ServerPlayer recipient = server.getPlayerList().getPlayer(recipientId);
        if (recipient == null) {
            LAST_CONVERSATION.remove(sender.getUUID());
            context.getSource().sendFailure(
                    Component.literal("That player is no longer online. Start a new conversation with /dm.")
            );
            return 0;
        }

        rememberConversation(sender, recipient);
        deliverMessage(sender, recipient, message);
        return 1;
    }

    private static boolean isValidMessage(
            CommandContext<CommandSourceStack> context,
            String message
    ) {
        if (message.isEmpty()) {
            context.getSource().sendFailure(Component.literal("Message cannot be empty."));
            return false;
        }
        if (message.length() > MAX_MESSAGE_LENGTH) {
            context.getSource().sendFailure(
                    Component.literal("Messages are limited to " + MAX_MESSAGE_LENGTH + " characters.")
            );
            return false;
        }
        return true;
    }

    private static void rememberConversation(ServerPlayer first, ServerPlayer second) {
        LAST_CONVERSATION.put(first.getUUID(), second.getUUID());
        LAST_CONVERSATION.put(second.getUUID(), first.getUUID());
    }

    private static void deliverMessage(ServerPlayer sender, ServerPlayer recipient, String message) {
        String senderName = sender.getName().getString();
        String recipientName = recipient.getName().getString();

        // Structured text components keep names and message text separate from formatting.
        Component notification = Component.empty()
                .append(Component.literal("✉ New message from ").withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal(senderName).withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" » ").withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(message).withStyle(ChatFormatting.WHITE));

        recipient.sendOverlayMessage(notification);

        Component confirmation = Component.empty()
                .append(Component.literal("[You → ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(recipientName).withStyle(ChatFormatting.LIGHT_PURPLE))
                .append(Component.literal("] ").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(message).withStyle(ChatFormatting.WHITE));

        sender.sendSystemMessage(confirmation);
    }
}
