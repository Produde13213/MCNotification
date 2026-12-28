<div align="center">

# MCNotification

**Private messages that get noticed.**

A lightweight, server-side Fabric mod that sends private messages with an on-screen notification — so players don't have to keep the chat window open.

[![Build](https://github.com/Produde13213/MCNotification/actions/workflows/build.yml/badge.svg)](https://github.com/Produde13213/MCNotification/actions/workflows/build.yml)
![Minecraft](https://img.shields.io/badge/Minecraft-26.4.1-brightgreen)
![Fabric](https://img.shields.io/badge/Loader-Fabric-orange)
![Java](https://img.shields.io/badge/Java-25-blue)
![License](https://img.shields.io/badge/License-MIT-blue)

</div>

---

## What it does

MCNotification adds a simple private-messaging system to your Fabric server:

- **Private DMs** — send a message directly to another online player.
- **On-screen alert** — the recipient sees the message in the Action Bar, without opening chat.
- **Quick replies** — reply to the most recent conversation with one short command.
- **Server-side only** — install it on the server; players do not need to install a client mod.
- **Lightweight** — no database, account, or external service required.

### Bedrock players

The notification is sent using Minecraft's server-side Action Bar API, rather than a custom client screen. This is intended to work with Geyser-connected Bedrock players too, but exact behaviour can vary by Geyser and Bedrock version. **Bedrock support has not yet been confirmed in a live test.**

## Commands

| Command | What it does |
| --- | --- |
| `/dm <player> <message>` | Send a private message and notify that player. |
| `/reply <message>` | Reply to the last player in your conversation. |

Example:

```text
/dm Steve Meet me at spawn!
/reply Coming now!
```

Messages are limited to 160 characters so the on-screen alert stays readable. You cannot DM yourself.

> **Why `/dm`?** Vanilla Minecraft already uses `/msg`, `/tell`, and `/w`. MCNotification keeps its own command separate instead of overriding vanilla behaviour.

## Requirements

| Component | Version |
| --- | --- |
| Minecraft Java Edition | **26.4.1** |
| Fabric Loader | **0.20.1 or newer** |
| Fabric API | **0.170.1+26.4.1** |
| Java | **25** |

## Install on your server

1. Make sure your server is running **Fabric for Minecraft 26.4.1**.
2. Install the matching **Fabric API** in the server's `mods` folder.
3. Download the **MCNotification JAR** from the latest successful [GitHub Actions build](https://github.com/Produde13213/MCNotification/actions/workflows/build.yml) under **Artifacts**. (A packaged release will be added when a version is published.)
4. Put the MCNotification JAR in the server's `mods` folder.
5. Restart the server.

That's it. Players can use the commands immediately; they do not need the mod installed.

## Build from source

You need Java 25 and Gradle 9.9 or newer.

```bash
gradle build
```

The compiled JAR will be created in `build/libs/`.

## How it works

1. A player runs `/dm` or `/reply`.
2. The server resolves the recipient and validates the message.
3. MCNotification sends the recipient a vanilla Action Bar message.
4. The sender receives a confirmation in chat.

The latest conversation is kept in memory for the current server session. It is cleared when a player disconnects; no private-message history is stored.

## Troubleshooting

- **Unknown command:** confirm MCNotification is in the server's `mods` folder and check the server log for mod-loading errors.
- **No notification:** make sure the recipient is online and check that the server is running the supported Minecraft, Fabric Loader, and Fabric API versions.
- **Bedrock player doesn't see the alert:** verify the Geyser version and test with a Java player too. Bedrock display behaviour is not yet verified for every setup.

## Project status

The project is under active development. The build workflow checks that the source compiles, but a successful build alone does not prove in-game behaviour. Java multiplayer and Geyser/Bedrock testing are still required before calling the mod fully verified.

## Contributing

Bug reports and pull requests are welcome. When reporting a problem, include your Minecraft version, Fabric Loader version, Fabric API version, server log excerpt, and whether the affected player joined through Java or Geyser.

## License

MIT. See [LICENSE](LICENSE).
