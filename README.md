# MCNotification

<p align="center">
  <strong>Private messages. Instant on-screen alerts. No client mods.</strong><br>
  A lightweight, server-side Fabric mod for Minecraft 26.4.1.
</p>

MCNotification lets players send direct messages and alerts the recipient with an on-screen Action Bar notification. Install it once on the server: players do not need to download or install the mod.

## Features

- **Private messages** between online players.
- **On-screen notifications** sent through Minecraft's Action Bar.
- **Quick replies** with `/reply`.
- **Server-side only** — no client mod installation required.
- **Java players** can use it on a Fabric server.
- **Geyser-friendly design** — notifications use vanilla server-to-client messages; Bedrock compatibility should be tested with your exact Geyser version.

## Commands

| Command | Usage | Description |
| --- | --- | --- |
| `/dm` | `/dm <player> <message>` | Send a private message and notify the recipient. |
| `/reply` | `/reply <message>` | Reply to the last player who messaged you, or the last player you messaged. |

Example:

```text
/dm Steve Come to my base!
/reply On my way!
```

> **Why `/dm` instead of `/msg`?** Minecraft already provides vanilla `/msg`, `/tell`, and `/w` commands. MCNotification uses `/dm` so it does not conflict with or silently replace vanilla commands.

## Requirements

- Minecraft Java Edition **26.4.1**
- Fabric Loader **0.20.1 or newer**
- Fabric API **0.170.1+26.4.1**
- Java **25**

## Installation

1. Install Fabric Loader on your dedicated server for Minecraft 26.4.1.
2. Install the matching Fabric API version.
3. Download the MCNotification JAR from the repository's **Releases** page (when a release is published).
4. Put the JAR in the server's `mods` folder.
5. Start or restart the server.

Players do **not** need MCNotification installed on their own devices.

## Build from source

Make sure Java 25 and Gradle are installed, then run from the project directory:

**Windows**
```powershell
gradle build
```

**Linux**
```bash
gradle build
```

The built mod JAR will be in `build/libs/`.

## Bedrock / Geyser

MCNotification sends the notification using Minecraft's server-side Action Bar message API. Geyser translates many vanilla Java UI messages for Bedrock clients, but exact display behaviour can depend on the Geyser and Bedrock versions in use. Test it with your server before relying on it.

## Current status

This repository targets Minecraft 26.4.1 and contains the initial implementation. A successful build and in-game Java/Geyser test are still required before calling a release fully verified.

## License

MIT — see [LICENSE](LICENSE).
