## 中文

### 新功能

- Windows 小说阅读器新增双栏分页，左右两页连续排版，调整窗口大小后会重新分页并保留阅读位置。
- Android 12 及以上版本可在外观设置中选择跟随系统强调色。Android 11 及以上版本可用生物识别或设备凭据解锁应用。
- Web 端可按 Ctrl+K、⌘K 或斜杠键聚焦搜索框。
- Android、Apple、Windows 和 Linux 可在网络设置中手动填写 HTTP 代理，留空则跟随系统。Windows 和 Linux 需要重启应用才能生效。

### 改进

- Android 应用内更新支持断点续传，网络中断后会自动重试。下载失败时会提示检查网络、存储空间或安装包。
- 再次打开书库或发现页时，已缓存的封面更容易复用。浏览发现页时，后续内容会接着已加载的位置显示。
- iPhone 各标签页分别保留导航路径，iPad 和 macOS 宽屏支持分栏设置。macOS 新增独立设置窗口和搜索、刷新快捷键。
- Windows 可用标签页切换工作区。Linux 改进了侧栏导航、主题跟随和下载列表。手机和桌面 Web 现在共用一套主题配色。
- Android 手机上多选收藏或下载后，批量操作会显示在屏幕底部。

### 修复

- 修复了 Web 与原生端互相恢复备份时，音视频播放进度和小说阅读位置可能出错的问题。已导入的错误进度不会自动更正。
- 迁移收藏时会区分卷号和小数章节号，找不到唯一匹配的章节时保留原收藏。
- 修复了 Windows 小说双栏自动翻页速度不准确、提前标记已读的问题。
- Web 酒馆重新生成回答时，连接中断会保留原回答和已收到的片段。保存失败后可以重试。
- 修复了 Android 平板切换设置时可能丢失草稿、Apple 端历史记录删除确认范围不准确的问题。
- 删除下载时如果应用意外退出，下次启动会继续处理未完成的删除任务。Windows 和 Linux 可单独重试失败的任务。

### 插件更新

- 绅士漫画 0.0.11 修复了部分漫画只能阅读前三页的问题。

- 红迪 0.0.18 支持粘贴 /r/社区名/ 订阅社区，与完整链接共用同一条订阅。
- SpankBang 0.0.17 和 Hentai ASMR 0.0.7 默认展示热门内容。FC2 0.0.15 移除了原站已取消的类型筛选。
- Gamcore 0.0.4 和每日大赛 0.0.17 改进了站内搜索。RisuRealm 0.0.8 能识别没有匹配结果的搜索页。谷歌智能镜头 0.0.15 会跳过已失效的出处链接。
- PixiBB 0.0.13 在个别作品加载失败时仍可显示同页其他作品。PornPics 0.0.14 和 Lush Stories 0.0.11 改进了页面加载。
- 91视频 0.0.19 改进了评论读取和登录提示。Pornhub 0.0.18 修复了无评论时的报错。xHamster 0.0.5 支持更多视频的直接播放。

## English

### New

- The Windows novel reader can now show two consecutive pages side by side. Resizing the window repaginates the text and keeps your place.
- Android 12 and later can use the system accent color. On Android 11 and later, you can unlock the app with biometrics or your device credentials.
- On the web, press Ctrl+K, ⌘K or the slash key to focus the search field.
- Android, Apple, Windows and Linux now let you set an HTTP proxy in network settings. Leave it blank to use the system proxy. Restart the app on Windows and Linux to apply changes.

### Improvements

- Android can resume interrupted app updates and retries network failures automatically. Error messages now distinguish connection, storage and package issues.
- The library and Discover reuse cached covers more often when you return. Discover continues loading from where the previous results ended.
- Each iPhone tab keeps its own navigation history. Settings use a split view on larger iPad and Mac screens. macOS also adds a separate Settings window and shortcuts for search and refresh.
- Windows now uses tabs to switch workspaces. Linux improves sidebar navigation, system theme support and the downloads list. Mobile and desktop web browsers now share the same color palette.
- On Android phones, batch actions appear at the bottom of the screen when you select favorites or downloads.

### Fixes

- Fixed playback and novel reading positions when restoring backups between web and native apps. Previously imported positions are not corrected automatically.
- Moving favorites now accounts for volume numbers and decimal chapter numbers. The original favorite is kept when there is no unique chapter match.
- Fixed automatic page turn speed and premature read marks in the Windows two-column novel reader.
- When regenerating a Tavern reply on the web, a dropped connection now preserves the original reply and any new text received. You can retry a failed save.
- Fixed lost settings drafts on Android tablets and incorrect deletion confirmation scopes in Apple history.
- If the app closes unexpectedly while deleting downloads, it resumes the unfinished work at startup. Windows and Linux also let you retry individual failed deletions.

### Plugin updates

- WNACG 0.0.11 fixes an issue where only the first three pages of some comics were available.

- Reddit 0.0.18 accepts /r/community/ paths for subscriptions and treats them as the same community as the full URL.
- SpankBang 0.0.17 and Hentai ASMR 0.0.7 now open on popular content. FC2 0.0.15 removes a type filter that the site no longer offers.
- Gamcore 0.0.4 and Meiri Dasai 0.0.17 improve site search. RisuRealm 0.0.8 recognizes empty search results. Google Lens 0.0.15 skips expired source links.
- PixiBB 0.0.13 keeps other works on the page visible when individual entries fail to load. PornPics 0.0.14 and Lush Stories 0.0.11 improve page loading.
- 91Video 0.0.19 improves comment loading and sign-in prompts. Pornhub 0.0.18 fixes an error on videos with no comments. xHamster 0.0.5 supports direct playback for more videos.
