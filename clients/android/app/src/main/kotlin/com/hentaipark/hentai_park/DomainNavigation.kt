package com.hentaipark.hentai_park

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import uniffi.park_ffi.StorageException

internal val dimensionLabels = mapOf("all" to "全部", "twoD" to "二次元", "threeD" to "三次元")
internal val mediaLabels = mapOf("all" to "全部", "image" to "图片", "video" to "视频", "voice" to "音声", "other" to "其他")

private const val CUSTOM_TAB_PREFS = "park_custom_discovery_tabs"
private const val KEY_ALL_TAB_INDEX = "all_tab_index"

internal object DiscoveryTabOrderState {
    private var loaded = false
    var allIndex by mutableIntStateOf(0)
        private set

    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        allIndex = context.getSharedPreferences(CUSTOM_TAB_PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_ALL_TAB_INDEX, 0)
            .coerceAtLeast(0)
    }

    fun updateAllIndex(context: Context, index: Int) {
        val clamped = index.coerceAtLeast(0)
        allIndex = clamped
        loaded = true
        context.getSharedPreferences(CUSTOM_TAB_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_ALL_TAB_INDEX, clamped)
            .apply()
    }
}

internal fun orderedDiscoveryTabs(prefs: ReaderPreferences, allIndex: Int = DiscoveryTabOrderState.allIndex): List<String> {
    val domains = prefs.homeDomains
    val pos = allIndex.coerceIn(0, domains.size)
    return buildList(domains.size + 1) {
        addAll(domains.subList(0, pos))
        add("")
        addAll(domains.subList(pos, domains.size))
    }
}

internal fun homeScopeSummary(prefs: ReaderPreferences): String =
    prefs.tr(
        "聚合搜索：{dimension}、{media}",
        mapOf(
            "dimension" to prefs.tr(if (prefs.homeDimension == "all") "全部内容" else dimensionLabels.getValue(prefs.homeDimension)),
            "media" to prefs.tr(if (prefs.homeMedia == "all") "全部类型" else mediaLabels.getValue(prefs.homeMedia)),
        ),
    )

internal fun activeScopeFilterText(prefs: ReaderPreferences): String = buildList {
    if (prefs.homeDimension != "all") add(prefs.tr(dimensionLabels.getValue(prefs.homeDimension)))
    if (prefs.homeMedia != "all") add(prefs.tr(mediaLabels.getValue(prefs.homeMedia)))
}.joinToString(" · ")

@Composable
internal fun HomeBar(
    prefs: ReaderPreferences,
    onHome: () -> Unit,
    onRankings: () -> Unit,
    onReverseSearch: () -> Unit,
    onSearch: () -> Unit,
    onOpenScope: () -> Unit,
    onSubscriptions: () -> Unit,
    onAllSites: (() -> Unit)?,
    onHistory: () -> Unit,
    onTranslate: () -> Unit,
    showBlocked: Boolean,
    onToggleBlocked: () -> Unit,
    onTavern: () -> Unit,
    tabs: (@Composable () -> Unit)? = null,
) {
    val colors = MaterialTheme.colorScheme
    var menuExpanded by remember { mutableStateOf(false) }
    val activeScope = activeScopeFilterText(prefs)
    val density = LocalDensity.current
    val measure = rememberTextMeasurer()
    val labelStyle = MaterialTheme.typography.labelLarge
    val subscriptions = prefs.tr("订阅")
    val brandWidth = with(density) { measure.measure("HentaiPark", labelStyle).size.width.toDp() } + 16.dp
    val subscriptionWidth = with(density) { measure.measure(subscriptions, labelStyle).size.width.toDp() } + 40.dp

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = ParkGap.page, end = ParkGap.iconEdge),
    ) {
        val toolbarWidth = if (tabs == null) maxWidth else maxWidth - 320.dp
        val showShortcuts = toolbarWidth >= brandWidth + 240.dp
        val showSubscriptionLabel = toolbarWidth >= brandWidth + subscriptionWidth + (if (showShortcuts) 192.dp else 96.dp)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = (if (tabs == null) Modifier.weight(1f) else Modifier.width(brandWidth))
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        role = Role.Button,
                        onClickLabel = prefs.tr("返回主页"),
                        onClick = onHome,
                    )
                    .padding(end = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = "HentaiPark",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    color = colors.onSurfaceVariant,
                )
            }
            if (tabs != null) Box(Modifier.weight(1f)) { tabs() }
            if (showSubscriptionLabel) {
                TextButton(
                    onClick = onSubscriptions,
                    modifier = Modifier.heightIn(min = 48.dp),
                    contentPadding = PaddingValues(horizontal = ParkGap.s),
                    colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurfaceVariant),
                ) {
                    Icon(painterResource(R.drawable.subscription_alert), null, Modifier.size(18.dp))
                    Spacer(Modifier.width(ParkGap.xs))
                    Text(subscriptions, style = labelStyle, maxLines = 1)
                }
            } else {
                IconButton(onClick = onSubscriptions) {
                    Icon(painterResource(R.drawable.subscription_alert), subscriptions, Modifier.size(20.dp),
                        tint = colors.onSurfaceVariant)
                }
            }
            if (showShortcuts) IconButton(onClick = onRankings) {
                Icon(
                    painterResource(R.drawable.ranking_action),
                    contentDescription = prefs.tr("排行"),
                    modifier = Modifier.size(20.dp),
                    tint = colors.onSurfaceVariant,
                )
            }
            if (showShortcuts) IconButton(onClick = onReverseSearch) {
                Icon(
                    painterResource(R.drawable.image_search_action),
                    contentDescription = prefs.tr("搜图"),
                    modifier = Modifier.size(20.dp),
                    tint = colors.onSurfaceVariant,
                )
            }
            IconButton(onClick = onSearch) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(colors.surfaceContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painterResource(R.drawable.search_action),
                        contentDescription = prefs.tr("搜索"),
                        modifier = Modifier.size(18.dp),
                        tint = colors.onSurface,
                    )
                }
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        painterResource(R.drawable.more_action),
                        contentDescription = prefs.tr("更多"),
                        modifier = Modifier.size(20.dp),
                        tint = colors.onSurfaceVariant,
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    if (!showShortcuts) {
                        DropdownMenuItem(
                            text = { Text(prefs.tr("排行")) },
                            leadingIcon = { Icon(painterResource(R.drawable.ranking_action), null) },
                            onClick = { menuExpanded = false; onRankings() },
                        )
                        DropdownMenuItem(
                            text = { Text(prefs.tr("搜图")) },
                            leadingIcon = { Icon(painterResource(R.drawable.image_search_action), null) },
                            onClick = { menuExpanded = false; onReverseSearch() },
                        )
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                if (activeScope.isEmpty()) prefs.tr("筛选")
                                else "${prefs.tr("筛选")} · $activeScope",
                            )
                        },
                        leadingIcon = { Icon(painterResource(R.drawable.tune), null, Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onOpenScope() },
                    )
                    if (onAllSites != null) DropdownMenuItem(
                        text = { Text(prefs.tr("全部站点")) },
                        leadingIcon = { Icon(painterResource(R.drawable.nav_discovery), null, Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onAllSites() },
                    )
                    DropdownMenuItem(
                        text = { Text(prefs.tr("浏览历史")) },
                        leadingIcon = { Icon(painterResource(R.drawable.restore_order), null, Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onHistory() },
                    )
                    HorizontalDivider(color = colors.outlineVariant)
                    DropdownMenuItem(
                        text = { Text(prefs.tr("内容翻译")) },
                        leadingIcon = { Icon(painterResource(R.drawable.translate_action), null, Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onTranslate() },
                    )
                    DropdownMenuItem(
                        text = { Text(prefs.tr(if (showBlocked) "隐藏已屏蔽内容" else "显示已屏蔽内容")) },
                        leadingIcon = {
                            Icon(
                                painterResource(if (showBlocked) R.drawable.visibility_off else R.drawable.visibility),
                                null,
                                Modifier.size(20.dp),
                            )
                        },
                        onClick = { menuExpanded = false; onToggleBlocked() },
                    )
                    DropdownMenuItem(
                        text = { Text(prefs.tr("酒馆")) },
                        leadingIcon = { Icon(painterResource(R.drawable.settings_read), null, Modifier.size(20.dp)) },
                        onClick = { menuExpanded = false; onTavern() },
                    )
                }
            }
        }
    }
}

@Composable
internal fun DomainLinks(
    prefs: ReaderPreferences,
    current: String,
    openScope: () -> Unit,
    openAllSites: () -> Unit,
    inline: Boolean = false,
    select: (String) -> Unit,
) {
    val context = LocalContext.current
    LaunchedEffect(context) { DiscoveryTabOrderState.ensureLoaded(context) }
    var orderSheet by remember { mutableStateOf(false) }
    if (orderSheet) {
        DomainOrderSheet(prefs = prefs, dismiss = { orderSheet = false })
    }
    BoxWithConstraints(if (inline) Modifier.fillMaxWidth().padding(horizontal = ParkGap.s) else Modifier.fillMaxWidth().pageGutter()) {
        val maxLinkWidth = maxWidth * 0.4f
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            DomainTabs(prefs, current, openScope, select, Modifier.weight(1f))
            IconButton(
                onClick = { orderSheet = true },
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    painterResource(R.drawable.tune),
                    contentDescription = "自定义标签顺序",
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (current.isEmpty()) {
                VerticalDivider(Modifier.height(20.dp))
                TextButton(
                    onClick = openAllSites,
                    modifier = Modifier.heightIn(min = 48.dp).widthIn(max = maxLinkWidth),
                    contentPadding = PaddingValues(start = 10.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.onSurfaceVariant),
                ) {
                    Text(prefs.tr("全部站点"), Modifier.weight(1f, fill = false),
                        style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Icon(painterResource(R.drawable.settings_next), null, Modifier.size(16.dp))
                }
            }
        }
    }
    if (!inline) HorizontalDivider(Modifier.padding(horizontal = ParkGap.page), color = MaterialTheme.colorScheme.outlineVariant)
}

@Composable
private fun DomainTabs(
    prefs: ReaderPreferences,
    current: String,
    openScope: () -> Unit,
    select: (String) -> Unit,
    modifier: Modifier,
) {
    val tabs = remember(prefs.homeDomains, DiscoveryTabOrderState.allIndex) {
        orderedDiscoveryTabs(prefs, DiscoveryTabOrderState.allIndex)
    }
    val row = rememberLazyListState()
    val viewport by remember(row) { derivedStateOf { row.layoutInfo.viewportSize.width } }
    LaunchedEffect(current, tabs, viewport) {
        if (viewport == 0) return@LaunchedEffect
        val index = tabs.indexOf(current).coerceAtLeast(0)
        val layout = row.layoutInfo
        val selected = layout.visibleItemsInfo.firstOrNull { it.index == index }
        if (selected == null || selected.offset < layout.viewportStartOffset ||
            selected.offset + selected.size > layout.viewportEndOffset) {
            row.scrollToItem(index)
        }
    }
    LazyRow(
        state = row,
        modifier = modifier.selectableGroup().padding(end = if (current.isEmpty()) ParkGap.s else 0.dp),
        horizontalArrangement = Arrangement.spacedBy(ParkGap.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(tabs, key = { it.ifEmpty { "overview-all" } }) { id ->
            ParkTab(
                label = if (id.isEmpty()) prefs.tr("全部") else prefs.tr(domainNames[id] ?: id),
                selected = current == id,
                onClick = { select(id) },
                onLongClick = openScope,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DomainOrderSheet(
    prefs: ReaderPreferences,
    dismiss: () -> Unit,
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val defaults = remember { uniffi.park_ffi.discoveryDomains(emptyList(), "all", "all") }
    val list = rememberLazyListState()
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var draggingKey by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val allDomains = remember(prefs.domainOrder) {
        uniffi.park_ffi.discoveryDomains(prefs.domainOrder, "all", "all")
    }
    val sourceTabs = remember(prefs.homeDomains, DiscoveryTabOrderState.allIndex) {
        orderedDiscoveryTabs(prefs, DiscoveryTabOrderState.allIndex)
    }
    val draft = remember { mutableStateListOf<String>() }
    LaunchedEffect(sourceTabs, draggingKey) {
        if (draggingKey == null && draft.toList() != sourceTabs) {
            draft.clear()
            draft.addAll(sourceTabs)
        }
    }
    val density = LocalDensity.current
    fun swapNeighbors(key: String, notifyHaptic: Boolean) {
        val visible = list.layoutInfo.visibleItemsInfo
        val currentInfo = visible.firstOrNull { it.key == key } ?: return
        val fromIdx = draft.indexOfFirst { it.ifEmpty { "overview-all" } == key }
        if (fromIdx !in draft.indices) return
        val draggedTop = currentInfo.offset + dragOffsetY
        val draggedBottom = draggedTop + currentInfo.size
        // 只与紧邻的前后项按中点阈值交换，彻底避免边界抖动与连跳
        if (dragOffsetY > 0f && fromIdx < draft.lastIndex) {
            val nextKey = draft[fromIdx + 1].ifEmpty { "overview-all" }
            val nextInfo = visible.firstOrNull { it.key == nextKey }
            if (nextInfo != null && draggedBottom > nextInfo.offset + nextInfo.size * 0.5f) {
                draft.add(fromIdx + 1, draft.removeAt(fromIdx))
                dragOffsetY -= (nextInfo.offset - currentInfo.offset)
                if (notifyHaptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        } else if (dragOffsetY < 0f && fromIdx > 0) {
            val prevKey = draft[fromIdx - 1].ifEmpty { "overview-all" }
            val prevInfo = visible.firstOrNull { it.key == prevKey }
            if (prevInfo != null && draggedTop < prevInfo.offset + prevInfo.size * 0.5f) {
                draft.add(fromIdx - 1, draft.removeAt(fromIdx))
                dragOffsetY -= (prevInfo.offset - currentInfo.offset)
                if (notifyHaptic) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
        }
    }
    fun clampDragOffset(key: String) {
        val info = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key } ?: return
        val viewStart = list.layoutInfo.viewportStartOffset.toFloat()
        val viewEnd = list.layoutInfo.viewportEndOffset.toFloat()
        val minOffset = viewStart - info.offset
        val maxOffset = (viewEnd - info.size - info.offset).coerceAtLeast(minOffset)
        dragOffsetY = dragOffsetY.coerceIn(minOffset, maxOffset)
    }
    // 拖拽到列表顶部或底部边缘时按真实帧间隔平滑自动滚动（兼容 60Hz/120Hz），到顶/到底即停止不顿挫
    LaunchedEffect(draggingKey) {
        if (draggingKey == null) return@LaunchedEffect
        var lastNanos = 0L
        val maxSpeedPxPerSec = with(density) { 420.dp.toPx() }
        while (draggingKey != null) {
            val frameNanos = withFrameNanos { it }
            val dt = if (lastNanos == 0L) 0f else ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = frameNanos
            if (dt <= 0f) continue
            val key = draggingKey ?: break
            val info = list.layoutInfo.visibleItemsInfo.firstOrNull { it.key == key } ?: continue
            val viewStart = list.layoutInfo.viewportStartOffset.toFloat()
            val viewEnd = list.layoutInfo.viewportEndOffset.toFloat()
            val edge = ((viewEnd - viewStart) * 0.18f).coerceAtLeast(1f)
            val draggedTop = info.offset + dragOffsetY
            val draggedBottom = draggedTop + info.size
            val ratio = when {
                draggedTop < viewStart + edge && list.canScrollBackward ->
                    -((viewStart + edge - draggedTop) / edge).coerceIn(0f, 1f)
                draggedBottom > viewEnd - edge && list.canScrollForward ->
                    ((draggedBottom - (viewEnd - edge)) / edge).coerceIn(0f, 1f)
                else -> 0f
            }
            if (ratio != 0f) {
                val scrolled = list.scrollBy(ratio * maxSpeedPxPerSec * dt)
                if (scrolled != 0f) {
                    dragOffsetY += scrolled
                    clampDragOffset(key)
                    swapNeighbors(key, notifyHaptic = false)
                }
            }
        }
    }
    fun persist(nextTabs: List<String>) {
        if (saving) return
        saving = true
        val newAllIndex = nextTabs.indexOf("").coerceAtLeast(0)
        val movedDomains = nextTabs.filter { it.isNotEmpty() }
        val hiddenDomains = allDomains.filterNot { it in movedDomains }
        val mergedDomains = movedDomains + hiddenDomains
        scope.launch {
            try {
                DiscoveryTabOrderState.updateAllIndex(context, newAllIndex)
                prefs.saveDomainOrder(mergedDomains)
                failed = false
            } catch (_: StorageException) {
                failed = true
            } finally {
                saving = false
            }
        }
    }
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = { if (!saving && draggingKey == null) dismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetGesturesEnabled = draggingKey == null,
        containerColor = colors.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ParkGap.page)
                .navigationBarsPadding(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "自定义标签顺序（从左到右）",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        "按住右侧图标上下拖拽，卡片会随手指实时移动",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                TextButton(
                    enabled = !saving && draggingKey == null,
                    onClick = {
                        saving = true
                        scope.launch {
                            try {
                                DiscoveryTabOrderState.updateAllIndex(context, 0)
                                prefs.saveDomainOrder(defaults)
                                failed = false
                            } catch (_: StorageException) {
                                failed = true
                            } finally {
                                saving = false
                            }
                        }
                    },
                ) {
                    Text(prefs.tr("重置"))
                }
            }
            if (failed) {
                Text(
                    prefs.tr("保存失败，请重试"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                    modifier = Modifier.padding(top = ParkGap.xs),
                )
            }
            Spacer(Modifier.height(ParkGap.s))
            LazyColumn(
                state = list,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                itemsIndexed(draft, key = { _, id -> id.ifEmpty { "overview-all" } }) { index, id ->
                    val itemKey = id.ifEmpty { "overview-all" }
                    val label = if (id.isEmpty()) prefs.tr("全部") else prefs.tr(domainNames[id] ?: id)
                    val active = draggingKey == itemKey
                    val itemModifier = if (active) {
                        Modifier
                            .fillMaxWidth()
                            .zIndex(1f)
                            .graphicsLayer {
                                translationY = dragOffsetY
                                scaleX = 1.02f
                                scaleY = 1.02f
                                shadowElevation = 14.dp.toPx()
                            }
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .animateItem()
                    }
                    Surface(
                        color = if (active) colors.secondaryContainer else colors.surfaceContainerHigh,
                        shape = RoundedCornerShape(10.dp),
                        border = if (active) BorderStroke(1.dp, colors.primary) else null,
                        modifier = itemModifier,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .padding(start = 12.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${index + 1}. $label",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (active) colors.onSecondaryContainer else colors.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .pointerInput(itemKey, saving) {
                                        if (saving) return@pointerInput
                                        detectDragGestures(
                                            onDragStart = {
                                                draggingKey = itemKey
                                                dragOffsetY = 0f
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            },
                                            onDragEnd = {
                                                draggingKey = null
                                                dragOffsetY = 0f
                                                persist(draft.toList())
                                            },
                                            onDragCancel = {
                                                draggingKey = null
                                                dragOffsetY = 0f
                                                persist(draft.toList())
                                            },
                                            onDrag = { change, dragAmount ->
                                                change.consume()
                                                dragOffsetY += dragAmount.y
                                                clampDragOffset(itemKey)
                                                swapNeighbors(itemKey, notifyHaptic = true)
                                            },
                                        )
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painterResource(R.drawable.drag_handle),
                                    contentDescription = prefs.tr("排序") + " " + label,
                                    tint = if (active) colors.primary else colors.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                    if (index < draft.lastIndex && !active) {
                        HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                    }
                }
            }
            Spacer(Modifier.height(ParkGap.m))
        }
    }
}

@Composable
internal fun ActiveScopeBar(
    prefs: ReaderPreferences,
    current: String,
    openSheet: () -> Unit,
    select: (String) -> Unit,
) {
    val text = activeScopeFilterText(prefs)
    if (text.isEmpty()) return
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(horizontal = ParkGap.page, vertical = 2.dp)) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !saving, onClick = openSheet)
                    .padding(start = 12.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(painterResource(R.drawable.tune), null, Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${prefs.tr("筛选")} · $text",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    enabled = !saving,
                    onClick = {
                        saving = true
                        scope.launch {
                            try {
                                prefs.setHomeScope("all", "all")
                                if (current.isNotEmpty() && current !in prefs.homeDomains) select("")
                                failed = false
                            } catch (_: StorageException) {
                                failed = true
                            } finally {
                                saving = false
                            }
                        }
                    },
                ) {
                    Icon(
                        painterResource(R.drawable.close_action),
                        contentDescription = prefs.tr("重置"),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        if (failed) {
            Text(
                prefs.tr("保存失败，请重试"),
                style = MaterialTheme.typography.bodySmall,
                color = colors.error,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun HomeScopeSheet(
    prefs: ReaderPreferences,
    current: String,
    select: (String) -> Unit,
    dismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    fun apply(dimension: String, media: String) {
        if (saving) return
        saving = true
        scope.launch {
            try {
                prefs.setHomeScope(dimension, media)
                if (current.isNotEmpty() && current !in prefs.homeDomains) select("")
                failed = false
            } catch (_: StorageException) {
                failed = true
            } finally {
                saving = false
            }
        }
    }
    val colors = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismissRequest = { if (!saving) dismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surfaceContainerHigh,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ParkGap.page, vertical = ParkGap.s)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(ParkGap.m),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    prefs.tr("筛选"),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                if (prefs.homeDimension != "all" || prefs.homeMedia != "all") {
                    TextButton(
                        enabled = !saving,
                        onClick = { apply("all", "all") },
                    ) {
                        Text(prefs.tr("重置"))
                    }
                }
            }
            Text(
                prefs.tr("内容范围"),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(ParkGap.s),
                verticalArrangement = Arrangement.spacedBy(ParkGap.s),
            ) {
                dimensionLabels.forEach { (id, label) ->
                    val chosen = prefs.homeDimension == id
                    ScopeFilterChip(
                        label = prefs.tr(label),
                        selected = chosen,
                        enabled = !saving,
                        onClick = { apply(id, prefs.homeMedia) },
                    )
                }
            }
            Text(
                prefs.tr("媒体类型"),
                style = MaterialTheme.typography.titleSmall,
                color = colors.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(ParkGap.s),
                verticalArrangement = Arrangement.spacedBy(ParkGap.s),
            ) {
                mediaLabels.forEach { (id, label) ->
                    val chosen = prefs.homeMedia == id
                    ScopeFilterChip(
                        label = prefs.tr(label),
                        selected = chosen,
                        enabled = !saving,
                        onClick = { apply(prefs.homeDimension, id) },
                    )
                }
            }
            if (failed) {
                Text(
                    prefs.tr("保存失败，请重试"),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error,
                )
            }
            Spacer(Modifier.height(ParkGap.s))
        }
    }
}

@Composable
private fun ScopeFilterChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics {
                contentDescription = label
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) colors.secondaryContainer else colors.surfaceContainerHighest,
            contentColor = if (selected) colors.onSecondaryContainer else colors.onSurface,
            border = if (selected) BorderStroke(1.dp, colors.primary) else null,
        ) {
            Box(
                modifier = Modifier
                    .heightIn(min = 36.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                )
            }
        }
    }
}
