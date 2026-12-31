package com.hentaipark.hentai_park

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

// Only static editor labels belong here. Never search saved values or open editors to index them.
private val editorLabels = mapOf(
    "外观" to listOf("主题", "界面语言", "强调色", "每行封面数", "每行预览数", "优先最新", "显示已收藏标记",
        "发现页的分类", "相册列数", "收起同一作品的媒体", "屏幕刷新率", "只用在主要操作、进度、未读和选中状态上"),
    "阅读" to listOf("漫画", "小说", "字号", "预加载页数", "默认阅读模式", "双页显示", "首页单独显示",
        "拆分宽页", "翻页动画", "页间距", "裁剪白边", "点击翻页", "点击区域", "左右反转点击区域",
        "上下反转点击区域", "音量键翻页", "背景颜色", "屏幕方向", "显示页码", "保持屏幕常亮",
        "滤镜", "调暗", "护眼（暖色）", "灰度", "反色", "重置滤镜", "朗读速度", "自动滚动速度",
        "阅读模式", "阅读主题", "行距", "字体", "字距", "段间距", "页边距", "粗体", "两端对齐", "首行缩进",
        "亮度跟随系统", "亮度", "底部状态栏"),
    "播放设置" to listOf("音声", "后台播放", "直播弹幕", "弹幕显示区域", "双击快进/快退秒数", "长按倍速"),
    "短视频" to listOf("预加载视频数", "保留已看视频数"),
    "书架与下载" to listOf("更新策略", "收藏时选择分类", "管理分类", "读完后删除", "已读章节", "仅在 Wi-Fi 下下载",
        "使用移动数据时暂停，连上 Wi-Fi 后自动继续", "自动下载新章节", "书库更新发现新章节后自动加入下载队列",
        "显示", "收藏", "下载", "浏览历史", "未读数徽标", "已下载徽标", "站点图标", "导出 PDF",
        "每个文件最多页数", "下载并发", "同时下载站点数", "每站同时下载作品数", "每个下载任务的并发页数",
        "备份与恢复"),
    "搜索与翻译" to listOf("自动翻译搜索关键词", "按站点语言补充译词，无痕模式下暂停", "自动翻译可见内容", "标题、简介等远端文字按界面语言显示，原文保留",
        "翻译服务", "自定义 API", "接口地址", "模型名称", "API 密钥", "参与搜索的站点",
        "多语言搜索", "官方标签翻译包", "翻译包管理", "按站点和语言下载、更新或删除翻译包", "提醒下载标签词库"),
    "AI 服务设置" to listOf("酒馆", "模型名称", "API 密钥", "接口地址", "系统 Prompt", "温度",
        "最大输出 Token 数", "上下文 Token 数", "获取模型", "清除已保存的密钥"),
    "网络" to listOf("HTTP 代理", "每个站点的图片并发数", "省流量模式", "自定义 DoH", "备用 DNS",
        "原生请求解析失败时，通过 HTTPS 将站点或媒体域名发送给 Google。"),
    "隐私与安全" to listOf("无痕模式", "暂停记录历史、阅读进度与已读状态", "在线搜索联想", "开启后，输入中的关键词可能发送给多个站点。无痕模式下暂停。",
        "模糊封面", "在列表与预览中模糊所有封面", "应用锁", "离开多久后重新锁定", "防截屏与多任务预览",
        "最近任务中隐藏内容，并禁止截屏（Android）", "回复解锁并获取链接", "这个站点不再询问"),
    "订阅与通知" to listOf("自动检查订阅更新", "管理订阅站点与提醒", "订阅数量"),
    "内容过滤" to listOf("屏蔽词", "预设屏蔽", "同时匹配标题", "扩大匹配范围", "已屏蔽作品", "已屏蔽作者", "编辑屏蔽规则",
        "测试屏蔽规则"),
    "站点" to listOf("站点管理", "测速并自动排序", "添加站点"),
    "存储" to listOf("存储空间", "主页数据缓存", "媒体缓存", "书库数据库", "备份文件", "下载占用空间", "下载位置",
        "删除已读章节的下载", "清除某个站点的 Cookie"),
    "备份" to listOf("备份与恢复", "创建备份", "选择备份文件", "自动备份", "保留份数", "备份目录", "备份内容",
        "应用设置", "站点列表与站点设置", "站点登录与确认状态", "密码加密", "备份密码"),
    "关于" to listOf("更新", "启动时检查软件更新", "启动时检查插件更新", "检查软件更新",
        "每次启动检查软件版本，有更新时提示，确认后在应用内下载并由系统确认安装。",
        "每次启动检查官方插件，有更新时提示，确认后才安装。", "不再提示版本降级", "诊断", "运行日志", "查看应用错误、崩溃堆栈与系统退出信息",
        "开源许可证"),
)

@Composable
internal fun SettingsIndex(
    prefs: ReaderPreferences, title: String, enabledSites: Int?, state: LazyListState,
    query: String, changeQuery: (String) -> Unit, selected: String?, modifier: Modifier,
    open: (String) -> Unit,
) {
    val focus = remember { FocusRequester() }
    val manager = LocalFocusManager.current
    val term = query.trim()
    fun matches(text: String) = text.contains(term, ignoreCase = true)
    val groups = settingsGroups.mapNotNull { (group, sections) ->
        val heading = prefs.tr(group)
        val rows = sections.mapNotNull row@{ section ->
            val summary = if (section == "站点") enabledSites?.let {
                prefs.tr("{count} 个站点已启用", mapOf("count" to it.toString()))
            } else prefs.sectionSummary(section)
            val subtitle = if (matches(heading) || matches(prefs.tr(section)) || matches(summary.orEmpty())) {
                summary
            } else {
                editorLabels[section].orEmpty().firstOrNull { matches(prefs.tr(it)) }?.let { prefs.tr(it) }
                    ?: return@row null
            }
            section to subtitle
        }
        if (rows.isEmpty()) null else heading to rows
    }

    Column(modifier.fillMaxHeight().imePadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.widthIn(max = 760.dp).fillMaxWidth().heightIn(min = 48.dp).padding(horizontal = ParkGap.page),
            verticalAlignment = Alignment.CenterVertically) {
            ParkBarTitle(title)
            Text("HentaiPark", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontFamily = FontFamily.Serif)
        }
        ParkSearchInput(query, {
            changeQuery(it)
            state.requestScrollToItem(0)
        }, prefs.tr("搜索设置"), Modifier.widthIn(max = 760.dp).padding(horizontal = ParkGap.page).focusRequester(focus))
        LaunchedEffect(Unit) { focus.requestFocus() }

        LazyColumn(state = state, modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = ParkGap.page, vertical = ParkGap.l),
            verticalArrangement = Arrangement.spacedBy(ParkGap.l)) {
            if (groups.isEmpty()) item { Text(prefs.tr("没有匹配的设置")) }
            for ((heading, rows) in groups) {
                item(key = heading) {
                    SettingsGroup(heading) {
                        rows.forEachIndexed { index, (section, subtitle) ->
                            if (index > 0) SettingsDivider()
                            SettingAction(prefs.tr(section), subtitle?.takeIf(String::isNotBlank),
                                icon = settingsIcon(section), selected = section == selected) {
                                manager.clearFocus()
                                open(section)
                            }
                        }
                    }
                }
            }
        }
    }
}
