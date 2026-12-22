# TabHead

Client-side Fabric mod for Minecraft **1.21.11** (Java 21).

TabHead is designed to add the player's actual skin head immediately before the player's name in the in-game TAB player list:

`[player head] PlayerName`

## Requirements

- Minecraft 1.21.11
- Fabric Loader 0.18.0 or newer
- Fabric API for 1.21.11
- Java 21

## Build

Install Gradle 9.2.1 or newer, then run:

```bash
gradle build
```

The mod JAR is created in `build/libs/`.

## Install

Install Fabric for Minecraft 1.21.11, then put the built TabHead JAR and Fabric API into `.minecraft/mods`.

## Notes

This is a client-side visual mod. It is intended to use skin textures already supplied by the Minecraft player list connection; it does not download skins separately or require a server plugin.

The first GitHub Actions build will verify compatibility with the target Minecraft mappings and dependencies.
