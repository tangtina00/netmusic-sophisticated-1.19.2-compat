# 第三方源码与许可证说明

本仓库是非官方兼容补丁工作区，包含对以下项目源码的修改。所有原项目版权归各自作者所有。

| 项目 | 许可证 | 本仓库用途 |
| --- | --- | --- |
| NetMusic | MIT | 1.19.2 网络音乐播放、唱片机联动、歌词与播放修复 |
| SophisticatedCore | GPLv3 | 唱片机升级核心逻辑、服务端/客户端播放状态、JEI 兼容修复 |
| SophisticatedBackpacks | GPLv3 | 背包高级唱片机升级注册、资源、配方与配置 |
| SophisticatedStorage | GPLv3 | 存储高级唱片机升级注册、资源、配方与配置 |

`net_music_login_need-1.19.2-0.3` 仅作为可选运行时增强依赖提及，不包含在本仓库发布范围内。

## NetMusic - MIT

NetMusic 的 `mods.toml` 声明许可证为 MIT。以下为 MIT License 文本：

```text
MIT License

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## Sophisticated 系列 - GPLv3

SophisticatedCore、SophisticatedBackpacks、SophisticatedStorage 均随源码包含 GPLv3 许可证文件。修改版源码与二进制分发应继续遵守 GPLv3：

- 保留原许可证与版权说明。
- 明确标记这是非官方修改版。
- 发布 jar 时提供对应源码。
- 不对接收者施加 GPLv3 之外的额外限制。

---

# Third-Party Source and License Notice

This repository is an unofficial compatibility patch workspace. It contains modified source from the following projects. All original copyrights remain with their respective authors.

| Project | License | Usage in this repository |
| --- | --- | --- |
| NetMusic | MIT | 1.19.2 NetMusic playback, jukebox compatibility, lyrics, and playback fixes |
| SophisticatedCore | GPLv3 | Core jukebox upgrade logic, server/client playback state, and JEI compatibility fixes |
| SophisticatedBackpacks | GPLv3 | Backpack advanced jukebox upgrade registration, assets, recipes, and config |
| SophisticatedStorage | GPLv3 | Storage advanced jukebox upgrade registration, assets, recipes, and config |

`net_music_login_need-1.19.2-0.3` is mentioned only as an optional runtime enhancement dependency and is not included in the release scope of this repository.

## NetMusic - MIT

NetMusic declares MIT in its `mods.toml`. The MIT License text is included in the Chinese section above.

## Sophisticated Projects - GPLv3

SophisticatedCore, SophisticatedBackpacks, and SophisticatedStorage include GPLv3 license files in their source trees. Modified source and binary distribution should continue to comply with GPLv3:

- Keep the original license and copyright notices.
- Clearly mark this as an unofficial modified build.
- Provide corresponding source when distributing jars.
- Do not impose additional restrictions beyond GPLv3.
