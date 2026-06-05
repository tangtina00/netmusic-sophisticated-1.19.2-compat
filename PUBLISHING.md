# 发布流程

本文档记录本仓库的标准发布流程。它面向维护者，不是玩家安装说明。

## 1. 检查本地状态

发布前确认工作区干净：

```powershell
git status --short --branch
git log --oneline --decorate --graph --max-count=10
```

`git status` 应只显示当前分支，不应有未提交改动。

## 2. 绑定 GitHub 远程仓库

本地 Git 用户信息和远程仓库是两件事。即使已经配置过 GitHub 凭据，这个仓库仍然需要绑定一次 `origin`。

```powershell
git remote add origin https://github.com/tangtina00/netmusic-sophisticated-1.19.2-compat.git
git remote -v
```

如果 `origin` 已存在但地址不对，使用：

```powershell
git remote set-url origin https://github.com/tangtina00/netmusic-sophisticated-1.19.2-compat.git
git remote -v
```

## 3. 推送 main

第一次推送：

```powershell
git push -u origin main
```

`-u` 会把本地 `main` 和远程 `origin/main` 设为跟踪关系。之后可以直接使用：

```powershell
git push
```

## 4. 打 tag

Release 必须对应一个明确的源码快照。使用 annotated tag：

```powershell
git tag -a v1.19.2-compat.0.5 -m "Release v1.19.2-compat.0.5"
git push origin v1.19.2-compat.0.5
```

查看已有 tag：

```powershell
git tag --list --sort=-creatordate
```

## 5. 创建 GitHub Release

在 GitHub 页面进入：

```text
Releases -> Draft a new release
```

选择 tag：

```text
v1.19.2-compat.0.5
```

标题：

```text
v1.19.2-compat.0.5 - 网络音乐 x 精妙唱片机兼容补丁
v1.19.2-compat.0.5 - NetMusic x Sophisticated Jukebox Compatibility Patch
```

上传以下四个 jar：

- `netmusic-1.19.2-1.1.3-all.jar`
- `sophisticatedcore-1.19.2-0.6.4.605.jar`
- `sophisticatedbackpacks-1.19.2-3.20.2.1035.jar`
- `sophisticatedstorage-1.19.2-0.9.8.1573.jar`

## 6. Release 说明模板

```markdown
## 中文

非官方修改版。请不要将此版本的问题反馈给原作者作为官方版本问题。

基于：
- NetMusic 1.19.2-1.1.3
- SophisticatedCore 1.19.2-0.6.4.605
- SophisticatedBackpacks 1.19.2-3.20.2.1035
- SophisticatedStorage 1.19.2-0.9.8.1573

主要改动：
- 回迁 NetMusic 与 Sophisticated 唱片机升级兼容。
- 增加高级唱片机升级支持。
- 修复 JEI 11.6.x 配方转移崩溃。
- 修复 NetMusic 切歌叠播、停不掉、旧请求覆盖新请求等问题。
- 增加歌词、原版背景音乐暂缓与播放调试日志。

安装：
- 替换 Release 中的四个 jar。
- 四个 jar 建议作为同一套版本一起使用。
- 可选：安装 net_music_login_need-1.19.2-0.3 可支持会员/VIP 歌曲播放。

## English

Unofficial modified build. Please do not report issues from this build to the original authors as official-version bugs.

Based on:
- NetMusic 1.19.2-1.1.3
- SophisticatedCore 1.19.2-0.6.4.605
- SophisticatedBackpacks 1.19.2-3.20.2.1035
- SophisticatedStorage 1.19.2-0.9.8.1573

Main changes:
- Backports NetMusic compatibility with Sophisticated jukebox upgrades.
- Adds advanced jukebox upgrade support.
- Fixes JEI 11.6.x recipe transfer crashes.
- Fixes NetMusic overlapping playback, unstoppable playback, and stale playback requests after switching tracks.
- Adds lyrics, cautious vanilla background music suppression, and playback debug logs.

Installation:
- Replace the four jars attached to this release.
- Use the four jars as one matched set.
- Optional: install net_music_login_need-1.19.2-0.3 for member/VIP song playback support.
```

## 7. 后续开发分支

首次发布后建议创建 `dev` 分支：

```powershell
git switch -c dev
git push -u origin dev
```

之后：

- `main`：只放发布版本。
- `dev`：日常开发。
- `feature/<name>`：较大的单项功能。

---

# Publishing Workflow

This document records the standard release workflow for this repository. It is intended for maintainers, not end-user installation.

## 1. Check Local State

Before publishing, make sure the working tree is clean:

```powershell
git status --short --branch
git log --oneline --decorate --graph --max-count=10
```

`git status` should show only the current branch and no uncommitted changes.

## 2. Configure the GitHub Remote

Git user identity and a repository remote are separate concepts. Even if GitHub credentials are already configured, this repository still needs an `origin` remote.

```powershell
git remote add origin https://github.com/tangtina00/netmusic-sophisticated-1.19.2-compat.git
git remote -v
```

If `origin` already exists but points to the wrong URL, use:

```powershell
git remote set-url origin https://github.com/tangtina00/netmusic-sophisticated-1.19.2-compat.git
git remote -v
```

## 3. Push main

First push:

```powershell
git push -u origin main
```

`-u` sets local `main` to track remote `origin/main`. Later pushes can use:

```powershell
git push
```

## 4. Create a Tag

Every release must point to a clear source snapshot. Use an annotated tag:

```powershell
git tag -a v1.19.2-compat.0.5 -m "Release v1.19.2-compat.0.5"
git push origin v1.19.2-compat.0.5
```

List existing tags:

```powershell
git tag --list --sort=-creatordate
```

## 5. Create a GitHub Release

On GitHub, open:

```text
Releases -> Draft a new release
```

Select tag:

```text
v1.19.2-compat.0.5
```

Title:

```text
v1.19.2-compat.0.5 - 网络音乐 x 精妙唱片机兼容补丁
v1.19.2-compat.0.5 - NetMusic x Sophisticated Jukebox Compatibility Patch
```

Upload these four jars:

- `netmusic-1.19.2-1.1.3-all.jar`
- `sophisticatedcore-1.19.2-0.6.4.605.jar`
- `sophisticatedbackpacks-1.19.2-3.20.2.1035.jar`
- `sophisticatedstorage-1.19.2-0.9.8.1573.jar`

## 6. Release Notes Template

Use the bilingual template in the Chinese section above when drafting a GitHub Release.

## 7. Future Development Branches

After the first release, create a `dev` branch:

```powershell
git switch -c dev
git push -u origin dev
```

Use:

- `main`: released versions only.
- `dev`: regular development.
- `feature/<name>`: larger isolated changes.
