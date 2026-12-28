package org.michaelbel.mobiledevemoji

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import io.ktor.http.formUrlEncode
import kotlinx.serialization.json.Json
import org.michaelbel.mobiledevemoji.data.APP_NAME
import org.michaelbel.mobiledevemoji.data.ActionMode
import org.michaelbel.mobiledevemoji.data.Emoji
import org.michaelbel.mobiledevemoji.data.EmojiPack
import org.michaelbel.mobiledevemoji.data.EmojiResponse
import org.michaelbel.mobiledevemoji.data.GITHUB_URL
import org.michaelbel.mobiledevemoji.data.TELEGRAM_PACK_1
import org.michaelbel.mobiledevemoji.data.TELEGRAM_PACK_2
import org.michaelbel.mobiledevemoji.data.TELEGRAM_PACK_3
import org.michaelbel.mobiledevemoji.data.TELEGRAM_PACK_4
import org.michaelbel.mobiledevemoji.data.TELEGRAM_PACK_5
import org.michaelbel.mobiledevemoji.data.TELEGRAM_PACK_6
import org.michaelbel.mobiledevemoji.data.TELEGRAM_PACK_7
import org.michaelbel.mobiledevemoji.data.filterBy
import org.michaelbel.mobiledevemoji.data.pack
import org.michaelbel.mobiledevemoji.data.pack1
import org.michaelbel.mobiledevemoji.data.pack2
import org.michaelbel.mobiledevemoji.data.pack3
import org.michaelbel.mobiledevemoji.data.pack4
import org.michaelbel.mobiledevemoji.data.pack5
import org.michaelbel.mobiledevemoji.data.pack6
import org.michaelbel.mobiledevemoji.data.pack7
import org.michaelbel.mobiledevemoji.data.searchBy
import org.michaelbel.mobiledevemoji.ktx.decodeJsonToString
import org.michaelbel.mobiledevemoji.ktx.isMobileBrowser
import org.michaelbel.mobiledevemoji.svg.ThumbnailLoader
import org.michaelbel.mobiledevemoji.ui.EmojiIcon
import org.michaelbel.mobiledevemoji.ui.EmojiIconState
import org.michaelbel.mobiledevemoji.ui.FilterChips
import org.michaelbel.mobiledevemoji.ui.IconPreviewDialog
import org.michaelbel.mobiledevemoji.ui.IconPreviewDialogState
import org.michaelbel.mobiledevemoji.ui.PackHeader
import org.michaelbel.mobiledevemoji.ui.SearchWidget
import org.michaelbel.mobiledevemoji.ui.topbar.FiltersIcon
import org.michaelbel.mobiledevemoji.ui.topbar.GithubIcon
import org.michaelbel.mobiledevemoji.ui.topbar.SearchIcon
import org.michaelbel.mobiledevemoji.ui.topbar.TelegramIcon

private const val COLUMNS = 8

@Composable
fun MainContent() {
    val loader = remember { ThumbnailLoader() }
    val mobile = remember { isMobileBrowser() }
    var packs by remember { mutableStateOf<List<EmojiPack>>(emptyList()) }
    var filtersList by remember { mutableStateOf<List<String>>(emptyList()) }
    var preview by remember { mutableStateOf<IconPreviewDialogState?>(null) }
    val collapsedPacks = remember { mutableStateListOf<String>() }

    var currentActionMode: ActionMode by remember { mutableStateOf(ActionMode.None) }
    var selectedFilter by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }

    val filteredPacks = remember(packs, selectedFilter, searchQuery) {
        val query = searchQuery.trim()
        packs.map { pack ->
            pack.copy(icons = pack.icons.filterBy(selectedFilter).searchBy(query))
        }.filter { it.icons.isNotEmpty() }
    }

    val json = remember { Json { ignoreUnknownKeys = true } }
    val uriHandler = LocalUriHandler.current

    LaunchedEffect(Unit) {
        val responses = json.decodeFromString<List<EmojiResponse>>("icons.json".decodeJsonToString())
        filtersList = responses.flatMap { it.filters.orEmpty() }.distinct().sorted()
        val icons = responses.mapIndexed { index, response ->
            Emoji(
                emojiResponse = response,
                path = "${index.pack}/${response.id}.svg"
            )
        }
        packs = listOf(
            EmojiPack(
                name = "Pack 1",
                url = TELEGRAM_PACK_1,
                icons = icons.pack1
            ),
            EmojiPack(
                name = "Pack 2",
                url = TELEGRAM_PACK_2,
                icons = icons.pack2
            ),
            EmojiPack(
                name = "Pack 3",
                url = TELEGRAM_PACK_3,
                icons = icons.pack3
            ),
            EmojiPack(
                name = "Pack 4",
                url = TELEGRAM_PACK_4,
                icons = icons.pack4
            ),
            EmojiPack(
                name = "Pack 5",
                url = TELEGRAM_PACK_5,
                icons = icons.pack5
            ),
            EmojiPack(
                name = "Pack 6",
                url = TELEGRAM_PACK_6,
                icons = icons.pack6
            ),
            EmojiPack(
                name = "Pack 7",
                url = TELEGRAM_PACK_7,
                icons = icons.pack7
            )
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = APP_NAME
                        )
                    },
                    actions = {
                        Row(
                            modifier = Modifier
                                .padding(8.dp)
                                .fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SearchIcon(
                                onClick = { currentActionMode = if (currentActionMode is ActionMode.Search) ActionMode.None else ActionMode.Search }
                            )
                            FiltersIcon(
                                isFiltersEnabled = currentActionMode is ActionMode.Filters,
                                onClick = {
                                    currentActionMode = if (currentActionMode is ActionMode.Filters) ActionMode.None else ActionMode.Filters
                                    if (currentActionMode !is ActionMode.Filters) {
                                        selectedFilter = ""
                                    }
                                }
                            )
                            GithubIcon()
                            TelegramIcon()
                        }
                    }
                )
                when (currentActionMode) {
                    is ActionMode.Search -> {
                        SearchWidget(
                            query = searchQuery,
                            onQueryChanged = { query ->
                                searchQuery = query
                            }
                        )
                    }
                    else -> searchQuery = ""
                }
                when (currentActionMode) {
                    is ActionMode.Filters -> {
                        FilterChips(
                            filters = filtersList,
                            selectedFilter = selectedFilter,
                            onFilterSelected = { filter ->
                                selectedFilter = if (selectedFilter == filter) "" else filter
                            }
                        )
                    }
                    else -> selectedFilter = ""
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val packsPerRow = if (!mobile && maxWidth >= 1200.dp) 2 else 1
            val packWidth = (maxWidth - 32.dp - 32.dp * (packsPerRow - 1)) / packsPerRow
            val iconSize = (packWidth - 8.dp * (COLUMNS - 1)) / COLUMNS
            val sizePx = with(LocalDensity.current) { iconSize.roundToPx().coerceAtLeast(1) }
            val rowHeight = iconSize + 8.dp
            val cacheWindow = remember(rowHeight) {
                LazyLayoutCacheWindow(
                    ahead = rowHeight * 2,
                    behind = rowHeight
                )
            }
            val listState = rememberLazyListState()

            key(collapsedPacks.toList(), filteredPacks) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    cacheWindow = cacheWindow
                ) {
                    for ([index, group] in filteredPacks.chunked(packsPerRow).withIndex()) {
                        if (index > 0) {
                            item(
                                contentType = "packSpacing"
                            ) {
                                Spacer(Modifier.height(24.dp))
                            }
                        }
                        stickyHeader(
                            key = group.first().url,
                            contentType = "header"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background),
                                horizontalArrangement = Arrangement.spacedBy(32.dp)
                            ) {
                                for (pack in group) {
                                    val expanded = pack.url !in collapsedPacks
                                    PackHeader(
                                        packName = pack.name,
                                        packUrl = pack.url,
                                        expanded = expanded,
                                        onClick = {
                                            if (expanded) collapsedPacks.add(pack.url) else collapsedPacks.remove(pack.url)
                                        },
                                        modifier = Modifier.weight(1F)
                                    )
                                }
                                if (group.size < packsPerRow) {
                                    Spacer(Modifier.weight(1F))
                                }
                            }
                        }
                        val visibleIcons = group.map { pack -> if (pack.url in collapsedPacks) emptyList() else pack.icons }
                        val longestPack = visibleIcons.maxBy { it.size }
                        items(
                            count = (longestPack.size + COLUMNS - 1) / COLUMNS,
                            key = { longestPack[it * COLUMNS].emojiResponse.id },
                            contentType = { "iconRow" }
                        ) { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(32.dp)
                            ) {
                                repeat(packsPerRow) { packIndex ->
                                    val icons = visibleIcons.getOrNull(packIndex).orEmpty()
                                    Row(
                                        modifier = Modifier.weight(1F),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        repeat(COLUMNS) { column ->
                                            val emoji = icons.getOrNull(row * COLUMNS + column)
                                            if (emoji == null) {
                                                Spacer(Modifier.weight(1F))
                                            } else {
                                                EmojiIcon(
                                                    state = EmojiIconState(
                                                        emoji = emoji,
                                                        sizePx = sizePx,
                                                        mobile = mobile,
                                                        selected = emoji.emojiResponse.id == preview?.emoji?.emojiResponse?.id,
                                                        onClick = { selected, bitmap ->
                                                            preview = IconPreviewDialogState(
                                                                emoji = selected,
                                                                thumbnail = bitmap,
                                                                query = searchQuery,
                                                                onDismissRequest = { preview = null }
                                                            )
                                                        }
                                                    ),
                                                    loader = loader,
                                                    modifier = Modifier.weight(1F)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (packs.isNotEmpty() && filteredPacks.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Ничего не нашлось",
                        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    )

                    if (searchQuery.isNotBlank()) {
                        Button(
                            onClick = {
                                val query = searchQuery.trim()
                                val parameters = listOf(
                                    "title" to "Добавить новое эмодзи: $query",
                                    "body" to "Добавить эмодзи «$query».\nОтправлено из приложения."
                                ).formUrlEncode()
                                uriHandler.openUri("$GITHUB_URL/issues/new?$parameters")
                            },
                            modifier = Modifier
                                .padding(top = 16.dp)
                                .wrapContentSize()
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    append("Предложить добавить ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(searchQuery.trim()) }
                                    append(" на GitHub")
                                }
                            )
                        }
                    }
                }
            }
        }

        if (preview != null) {
            IconPreviewDialog(
                state = requireNotNull(preview)
            )
        }
    }
}
