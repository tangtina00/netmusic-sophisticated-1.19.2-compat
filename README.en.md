# NetMusic x Sophisticated Jukebox 1.19.2 Compatibility Patch

[中文](README.md)

This is an unofficial modified build for Minecraft Forge 1.19.2. It backports compatibility between NetMusic and Sophisticated jukebox upgrades, and ports the main advanced jukebox upgrade behavior to the 1.19.2 target.

This repository is not an official NetMusic or Sophisticated project. Please do not report issues from these modified builds to the original authors as official-version bugs.

## Supported Environment

- Minecraft Forge 1.19.2
- NetMusic 1.19.2-1.1.3
- SophisticatedCore 1.19.2-0.6.4.605
- SophisticatedBackpacks 1.19.2-3.20.2.1035
- SophisticatedStorage 1.19.2-0.9.8.1573

Optional: install `net_music_login_need-1.19.2-0.3` for member/VIP song playback support.

## Source Layout

This repository tracks only the modified 1.19.2 source trees corresponding to the four released jars:

- `1.19.2/NetMusic-1.19.2/NetMusic-1.19.2/`
- `1.19.2/SophisticatedCore-1.19.x/SophisticatedCore-1.19.x/`
- `1.19.2/SophisticatedBackpacks-1.19.x/SophisticatedBackpacks-1.19.x/`
- `1.19.2/SophisticatedStorage-1.19.x/SophisticatedStorage-1.19.x/`

The 1.20.1 reference source and `net_music_login_need` files are kept only as local development references and are not part of this repository's published source.

## Main Changes

- Allows NetMusic discs to play through Sophisticated jukebox upgrades.
- Backports the advanced jukebox upgrade with multiple disc slots, repeat, shuffle, previous/next controls, and related playback behavior.
- Fixes NetMusic streaming playback ordering issues that could cause overlapping, unstoppable, or stale playback after switching tracks.
- Fixes a crash when transferring JEI 11.6.x recipes into crafting upgrades in the affected environment.
- Adds jukebox lyric display and cautious vanilla background music suppression.
- Adds NetMusic storage playback debug logs under `netmusic-storage-debug/` in the game directory.

## Installation

Download the following four jars from GitHub Releases and replace the original jars in your modpack:

- `netmusic-1.19.2-1.1.3-all.jar`
- `sophisticatedcore-1.19.2-0.6.4.605.jar`
- `sophisticatedbackpacks-1.19.2-3.20.2.1035.jar`
- `sophisticatedstorage-1.19.2-0.9.8.1573.jar`

Use the four jars as one matched set. Replacing only part of the set may cause item registration, upgrade behavior, or network packet mismatches.

## Build

Use JDK 17. Sophisticated projects append the build number from `GITHUB_RUN_NUMBER`.

NetMusic:

```powershell
cd 1.19.2\NetMusic-1.19.2\NetMusic-1.19.2
.\gradlew.bat assemble
```

SophisticatedCore:

```powershell
cd 1.19.2\SophisticatedCore-1.19.x\SophisticatedCore-1.19.x
$env:GITHUB_RUN_NUMBER='605'
.\gradlew.bat assemble
```

SophisticatedBackpacks:

```powershell
cd 1.19.2\SophisticatedBackpacks-1.19.x\SophisticatedBackpacks-1.19.x
$env:GITHUB_RUN_NUMBER='1035'
.\gradlew.bat assemble
```

SophisticatedStorage:

```powershell
cd 1.19.2\SophisticatedStorage-1.19.x\SophisticatedStorage-1.19.x
$env:GITHUB_RUN_NUMBER='1573'
.\gradlew.bat assemble
```

## Licenses

This repository contains modified source from multiple original projects:

- NetMusic: MIT
- SophisticatedCore: GNU General Public License v3.0
- SophisticatedBackpacks: GNU General Public License v3.0
- SophisticatedStorage: GNU General Public License v3.0

See [NOTICE.md](NOTICE.md). When distributing binary jars, provide the corresponding source from the matching repository tag.
