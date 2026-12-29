## 中文

### 新功能

- Web 启动时可自动更新随镜像提供的内置插件。需要新增权限的更新会留待审阅，手动回滚的版本和自行安装的插件会保留。
- Apple 端的酒馆会话会自动保存输入中的草稿。无痕模式和临时会话不保存草稿。

### 改进

- 收藏操作更清楚地区分本地书架和原站账号。向原站提交收藏、点赞或评分前，可核对站点、作品和当前账号。
- Android 改进了窄屏和大字体下的导航、书架与下载页面。Apple 端优化了分栏浏览、图片预览和视频播放控制。
- Windows 和 Linux 改进了音视频定位、续播和系统媒体控制。长时间播放、暂停和切换曲目时会保存进度。
- Web 搜索栏在窄屏上更方便操作。列表会等封面接近屏幕时再申请加载，封面授权过期后可重新获取。

### 修复

- 跨站迁移进度时，只匹配两站都能唯一确定的完整章节标题，避免混淆同章的上、下篇。目录不完整或有进度无法匹配时会保留原收藏。
- 修复了反复导入备份可能导致较新进度回退、第一页阅读状态丢失或部分章节进度遗漏的问题。
- 修复了下载过程中追加的章节可能被跳过、暂停的任务被误报为存储错误，以及 Web 重新下载章节后无法再次删除的问题。
- 修复了 Web 部分视频拖动进度后播放异常的问题，粘贴站点 Cookie 时也能识别末尾或连续出现的分号。
- 修复了 Android 7 阅读器的兼容性问题，以及音声进度保存失败后可能无法重试的问题。

### 插件更新

- 绅士漫画 0.0.12 修复了部分章节图片无法加载的问题。每日大赛 0.0.20 改进了线路切换和页面重试。
- E-Hentai 0.0.29 和 Gelbooru 0.0.14 更准确地提示临时访问限制和请求过于频繁的情况。
- Hanime1 0.0.17 修正了月份筛选，JavDB 0.0.7 修复了评分与投票人数混在一起的问题。
- Gamcore 0.0.6 在搜索受限时可改用标题查找。TubeSafari 0.0.13 改进了站点要求重新加载时的处理。

## English

### New

- Web can now update bundled plugins at startup. Updates that need new permissions wait for review. Manually rolled-back versions and independently installed plugins stay in place.
- Tavern chats on Apple devices save drafts as you type. Incognito and temporary sessions keep drafts out of storage.

### Improvements

- Favorite actions distinguish your local library from your account on the site. Check the site, work and current account before submitting a favorite, like or rating.
- Android navigation, library and download screens work better on narrow displays and with large text. Apple devices get improved split views, image previews and video controls.
- Windows and Linux improve seeking, resume playback and system media controls. Progress is saved during long sessions, on pause and when switching tracks.
- Web search is easier to use on narrow screens. Lists wait until covers approach the screen to request access and can renew expired access.

### Fixes

- Moving progress between sites now requires a unique full chapter title on both sites, keeping chapters with the same number but different parts separate. The original favorite stays in place if the chapter list is incomplete or any progress cannot be matched.
- Fixed cases where importing a backup repeatedly could overwrite newer progress, lose reading status on the first page or skip progress for some chapters.
- Fixed downloads skipping chapters added mid-download and reporting paused tasks as storage errors. On Web, chapters can be deleted again after downloading them a second time.
- Fixed playback after seeking in some Web videos. Web also accepts pasted site cookies with trailing or consecutive semicolons.
- Fixed a reader compatibility issue on Android 7 and a problem that could prevent the Android audio player from retrying a failed progress save.

### Plugin updates

- WNACG 0.0.12 fixes missing images in some chapters. MRDS 0.0.20 improves server switching and page retries.
- E-Hentai 0.0.29 and Gelbooru 0.0.14 give clearer messages for temporary access restrictions and rate limits.
- Hanime1 0.0.17 corrects the month filter. JavDB 0.0.7 separates ratings from vote counts.
- Gamcore 0.0.6 can search by title when site search is restricted. TubeSafari 0.0.13 improves handling of pages that require a reload.
