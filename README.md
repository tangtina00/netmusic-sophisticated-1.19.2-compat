# 网络音乐 x 精妙唱片机 1.19.2 兼容补丁

非官方修改版，用于在 Minecraft Forge 1.19.2 中补全 NetMusic 与 Sophisticated 系列唱片机升级的兼容，并回迁高级唱片机升级的主要功能。

本仓库不是 NetMusic 或 Sophisticated 系列的官方仓库。请不要把这里的构建产物反馈给原作者当作官方版本问题。

# NetMusic x Sophisticated Jukebox 1.19.2 Compatibility Patch

This is an unofficial modified build for Minecraft Forge 1.19.2. It backports compatibility between NetMusic and Sophisticated jukebox upgrades, and ports the main advanced jukebox upgrade behavior to the 1.19.2 target.

This repository is not an official NetMusic or Sophisticated project. Please do not report issues from these modified builds to the original authors as official-version bugs.

## 支持环境

- Minecraft Forge 1.19.2
- NetMusic 1.19.2-1.1.3
- SophisticatedCore 1.19.2-0.6.4.605
- SophisticatedBackpacks 1.19.2-3.20.2.1035
- SophisticatedStorage 1.19.2-0.9.8.1573

可选：安装 `net_music_login_need-1.19.2-0.3` 可支持会员/VIP 歌曲播放。

## Supported Environment

- Minecraft Forge 1.19.2
- NetMusic 1.19.2-1.1.3
- SophisticatedCore 1.19.2-0.6.4.605
- SophisticatedBackpacks 1.19.2-3.20.2.1035
- SophisticatedStorage 1.19.2-0.9.8.1573

Optional: install `net_music_login_need-1.19.2-0.3` for member/VIP song playback support.

## 主要改动

- 让 NetMusic 唱片可以放入 Sophisticated 唱片机升级中播放。
- 回迁高级唱片机升级，支持多唱片槽、循环、随机、上一首/下一首等播放控制。
- 修复 NetMusic 流式播放在切歌时可能叠播、停不掉或旧请求覆盖新请求的问题。
- 修复特定 JEI 11.6.x 环境下配方转移到合成升级导致崩溃的问题。
- 增加唱片机歌词显示与谨慎的原版背景音乐暂缓逻辑。
- 增加 NetMusic 存储播放调试日志，日志位于游戏目录下的 `netmusic-storage-debug/`。

## Main Changes

- Allows NetMusic discs to play through Sophisticated jukebox upgrades.
- Backports the advanced jukebox upgrade with multiple disc slots, repeat, shuffle, previous/next controls, and related playback behavior.
- Fixes NetMusic streaming playback ordering issues that could cause overlapping, unstoppable, or stale playback after switching tracks.
- Fixes a crash when transferring JEI 11.6.x recipes into crafting upgrades in the affected environment.
- Adds jukebox lyric display and cautious vanilla background music suppression.
- Adds NetMusic storage playback debug logs under `netmusic-storage-debug/` in the game directory.

## 安装

从 GitHub Release 下载并替换以下四个 jar：

- `netmusic-1.19.2-1.1.3-all.jar`
- `sophisticatedcore-1.19.2-0.6.4.605.jar`
- `sophisticatedbackpacks-1.19.2-3.20.2.1035.jar`
- `sophisticatedstorage-1.19.2-0.9.8.1573.jar`

四个 jar 建议作为同一套版本一起使用。只替换其中一部分可能导致物品注册、升级逻辑或网络包不一致。

## Installation

Download the following four jars from GitHub Releases and replace the original jars in your modpack:

- `netmusic-1.19.2-1.1.3-all.jar`
- `sophisticatedcore-1.19.2-0.6.4.605.jar`
- `sophisticatedbackpacks-1.19.2-3.20.2.1035.jar`
- `sophisticatedstorage-1.19.2-0.9.8.1573.jar`

Use the four jars as one matched set. Replacing only part of the set may cause item registration, upgrade behavior, or network packet mismatches.

## 构建

使用 JDK 17。Sophisticated 系列通过 `GITHUB_RUN_NUMBER` 拼接构建号。

NetMusic：

```powershell
cd 1.19.2\NetMusic-1.19.2\NetMusic-1.19.2
.\gradlew.bat assemble
```

SophisticatedCore：

```powershell
cd 1.19.2\SophisticatedCore-1.19.x\SophisticatedCore-1.19.x
$env:GITHUB_RUN_NUMBER='605'
.\gradlew.bat assemble
```

SophisticatedBackpacks：

```powershell
cd 1.19.2\SophisticatedBackpacks-1.19.x\SophisticatedBackpacks-1.19.x
$env:GITHUB_RUN_NUMBER='1035'
.\gradlew.bat assemble
```

SophisticatedStorage：

```powershell
cd 1.19.2\SophisticatedStorage-1.19.x\SophisticatedStorage-1.19.x
$env:GITHUB_RUN_NUMBER='1573'
.\gradlew.bat assemble
```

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

## 许可证

本仓库包含来自多个原项目的修改源码：

- NetMusic: MIT
- SophisticatedCore: GNU General Public License v3.0
- SophisticatedBackpacks: GNU General Public License v3.0
- SophisticatedStorage: GNU General Public License v3.0

详见 [NOTICE.md](NOTICE.md)。发布二进制 jar 时，应同时提供本仓库对应 tag 的源码。

## Licenses

This repository contains modified source from multiple original projects:

- NetMusic: MIT
- SophisticatedCore: GNU General Public License v3.0
- SophisticatedBackpacks: GNU General Public License v3.0
- SophisticatedStorage: GNU General Public License v3.0

See [NOTICE.md](NOTICE.md). When distributing binary jars, provide the corresponding source from the matching repository tag.
