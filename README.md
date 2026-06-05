# 网络音乐 x 精妙唱片机 1.19.2 兼容补丁

[English](README.en.md)

这是一个非官方修改版，用于在 Minecraft Forge 1.19.2 中补全 NetMusic 与 Sophisticated 系列唱片机升级的兼容，并回迁高级唱片机升级的主要功能。

本仓库不是 NetMusic 或 Sophisticated 系列的官方仓库。请不要把这里的构建产物反馈给原作者当作官方版本问题。

## 支持环境

- Minecraft Forge 1.19.2
- NetMusic 1.19.2-1.1.3
- SophisticatedCore 1.19.2-0.6.4.605
- SophisticatedBackpacks 1.19.2-3.20.2.1035
- SophisticatedStorage 1.19.2-0.9.8.1573

可选：安装 `net_music_login_need-1.19.2-0.3` 可支持会员/VIP 歌曲播放。

## 源码结构

本仓库只跟踪本次发布四个 jar 对应的 1.19.2 修改版源码：

- `1.19.2/NetMusic-1.19.2/NetMusic-1.19.2/`
- `1.19.2/SophisticatedCore-1.19.x/SophisticatedCore-1.19.x/`
- `1.19.2/SophisticatedBackpacks-1.19.x/SophisticatedBackpacks-1.19.x/`
- `1.19.2/SophisticatedStorage-1.19.x/SophisticatedStorage-1.19.x/`

1.20.1 参考源码和 `net_music_login_need` 相关文件仅作为本地开发参考保留，不属于本仓库发布源码。

## 主要改动

- 让 NetMusic 唱片可以放入 Sophisticated 唱片机升级中播放。
- 回迁高级唱片机升级，支持多唱片槽、循环、随机、上一首/下一首等播放控制。
- 修复 NetMusic 流式播放在切歌时可能叠播、停不掉或旧请求覆盖新请求的问题。
- 修复特定 JEI 11.6.x 环境下配方转移到合成升级导致崩溃的问题。
- 增加唱片机歌词显示与谨慎的原版背景音乐暂缓逻辑。
- 增加 NetMusic 存储播放调试日志，日志位于游戏目录下的 `netmusic-storage-debug/`。

## 安装

从 GitHub Release 下载并替换以下四个 jar：

- `netmusic-1.19.2-1.1.3-all.jar`
- `sophisticatedcore-1.19.2-0.6.4.605.jar`
- `sophisticatedbackpacks-1.19.2-3.20.2.1035.jar`
- `sophisticatedstorage-1.19.2-0.9.8.1573.jar`

四个 jar 建议作为同一套版本一起使用。只替换其中一部分可能导致物品注册、升级逻辑或网络包不一致。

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

## 许可证

本仓库包含来自多个原项目的修改源码：

- NetMusic：MIT
- SophisticatedCore：GNU General Public License v3.0
- SophisticatedBackpacks：GNU General Public License v3.0
- SophisticatedStorage：GNU General Public License v3.0

详见 [NOTICE.md](NOTICE.md)。发布二进制 jar 时，应同时提供本仓库对应 tag 的源码。
