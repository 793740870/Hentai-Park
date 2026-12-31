## 中文

### 新功能

- 在设置页搜索功能名称，点击结果即可跳到对应设置。
- Android 和 Apple 设备可批量检测所选站点，按结果筛选并手动停用。Apple 设备也可以从仓库批量审阅和安装站点。
- 点击短视频卡片即可从所选视频开始播放。默认循环当前视频，打开“自动连播”后按列表顺序播放。短剧支持上下滑动切集。
- Linux 阅读器支持章内搜索、分页翻阅和从当前位置朗读，在线阅读和离线阅读都能从目录切章。
- Web 服务端可在“隐私与安全”中设置实例账号和密码，在“网络”中调整代理、自定义 DoH 和内网模型访问权限。

### 改进

- Web 端从下载列表打开作品时，可在已下载的章节间切换，查看离线字幕并从上次的位置继续播放。
- Windows 和 Linux 可调整双击快进或快退的秒数和长按播放倍速。Windows 支持在图文详情中连续浏览图片和视频。
- 双页阅读漫画时，宽页可以独占一屏。Apple、Windows 和 Linux 的本地漫画阅读也支持双页显示。
- 酒馆可连接可信内网中的模型服务。使用 HTTP 时不能发送 API 密钥，对话内容会以明文传输。
- 漫画导出会缩短过长的文件名，保留已有的同名文件。导出失败时会提示检查存储空间、写入权限或下载内容。

### 修复

- 修复了从本地文件安装站点插件后，恢复备份时可能误报文件无效的问题。
- 修复了调整字号、重新排版或切换章节后，小说阅读进度可能跳到错误位置的问题。
- 修复了站点检测结果刷新时，正在进行的插件安装或更新可能中断的问题。
- 修复了 Windows 设置搜索框使用输入法时，候选词尚未确认就触发搜索的问题。

### 插件更新

- Pixiv 0.0.19 支持浏览、搜索和阅读小说。Web、macOS、Linux 和 Windows 还可搜索作者并浏览作者主页。
- MissAV 0.0.21 保留首次访问时的站点验证入口，方便验证后重试原请求。

### 注意事项

- Web 旧实例如使用环境变量配置代理、DoH、Fake-IP 或本地模型，请先保留原 Compose 文件和变量启动新版，确认网络设置后再换用新模板。
- 设置或更改 Web 实例账号后，所有设备都需重新登录。初始凭据随即失效，请妥善保存新账号和密码。

## English

### New

- Search for a feature in Settings and select a result to jump to the corresponding control.
- On Android and Apple devices, check several sites at once, filter by availability and choose which sites to disable. Apple devices can also review and install multiple sites from a repository.
- Select a short video to start playback from that card. It loops by default. Turn on autoplay to continue through the list, or swipe up and down to switch episodes of a short drama.
- On Linux, search within a chapter, turn pages or start reading aloud from your current position. Use the chapter list to switch chapters online or offline.
- On a Web server, set an instance username and password under Privacy and Security. Manage the proxy, custom DNS over HTTPS and access to local network models under Network.

### Improvements

- Open a work from Web downloads to switch between downloaded chapters, view offline subtitles and resume playback where you left off.
- On Windows and Linux, choose how far to skip with a double click and how fast to play while holding down the button. On Windows, browse images and videos together in a post.
- Wide comic pages can take up the entire spread in two-page mode. Local comics on Apple devices, Windows and Linux also support two-page viewing.
- Tavern can connect to model services on a trusted local network. HTTP connections send conversations in plain text and cannot use API keys.
- Comic exports shorten long filenames and preserve existing files with the same name. Error messages help identify storage, permission and download issues.

### Fixes

- Fixed an issue where installing a site plugin from a local file could cause valid backups to be rejected during restore.
- Fixed incorrect reading positions after changing font size, reflowing a novel or switching chapters.
- Fixed an issue where refreshing site availability could interrupt a plugin installation or update.
- Fixed Settings search on Windows triggering before an input method finished composing text.

### Plugin updates

- Pixiv 0.0.19 adds novel browsing, search and reading. On Web, macOS, Linux and Windows, you can also search for creators and browse their profiles.
- MissAV 0.0.21 keeps the original site verification prompt available so you can retry the request after verification.

### Notes

- If your Web instance uses environment variables for a proxy, DNS over HTTPS, Fake-IP or local models, start the new image with your existing Compose file and variables. Check your network settings before switching to the new template.
- Setting or changing the Web instance account signs out all devices and invalidates the initial credential. Keep the new username and password in a safe place.
