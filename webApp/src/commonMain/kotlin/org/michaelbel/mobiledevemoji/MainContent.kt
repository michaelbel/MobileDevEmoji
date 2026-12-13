package org.michaelbel.mobiledevemoji

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.michaelbel.mobiledevemoji.data.APP_NAME
import org.michaelbel.mobiledevemoji.data.ActionMode
import org.michaelbel.mobiledevemoji.data.Emoji
import org.michaelbel.mobiledevemoji.data.EmojiPack
import org.michaelbel.mobiledevemoji.data.EmojiResponse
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
import org.michaelbel.mobiledevemoji.issue.NetworkClient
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
    val scope = rememberCoroutineScope()

    val submittedQueries = remember { mutableStateListOf<String>() }
    val alreadySubmitted = searchQuery.trim().isNotEmpty() && submittedQueries.any { it.equals(searchQuery.trim(), ignoreCase = true) }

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
            val spacing = if (mobile) 8.dp else 0.dp
            val gridModifier = if (mobile) Modifier.fillMaxSize() else Modifier.width(888.dp).fillMaxHeight()
            val iconSize = if (mobile) (maxWidth - 32.dp - spacing * (COLUMNS - 1)) / COLUMNS else 100.dp
            val sizePx = with(LocalDensity.current) { iconSize.roundToPx().coerceAtLeast(1) }
            val rowHeight = if (mobile) iconSize + spacing else 108.dp
            val cacheWindow = remember(rowHeight) {
                LazyLayoutCacheWindow(
                    ahead = rowHeight * 2,
                    behind = rowHeight
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(count = COLUMNS),
                modifier = gridModifier,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(spacing),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                cacheWindow = cacheWindow
            ) {
                for (pack in filteredPacks) {
                    val expanded = pack.url !in collapsedPacks
                    item(
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = "header"
                    ) {
                        PackHeader(
                            packName = pack.name,
                            packUrl = pack.url,
                            expanded = expanded,
                            onClick = {
                                if (expanded) collapsedPacks.add(pack.url) else collapsedPacks.remove(pack.url)
                            },
                            modifier = if (pack.url == TELEGRAM_PACK_1) Modifier else Modifier.padding(top = 32.dp)
                        )
                    }
                    if (expanded) {
                        items(
                            items = pack.icons,
                            key = { it.emojiResponse.id },
                            contentType = { "icon" }
                        ) { emoji ->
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
                                loader = loader
                            )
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
                        style = MaterialTheme.typography.titleMedium.copy(color = MaterialTheme.colorScheme.onBackground)
                    )

                    when {
                        alreadySubmitted -> {
                            Text(
                                text = buildAnnotatedString {
                                    append("Запрос на добавление ")
                                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(searchQuery.trim()) }
                                    append(" отправлен.\nМаксимальная благодарочка")
                                },
                                modifier = Modifier.padding(top = 16.dp),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onBackground)
                            )
                        }
                        else -> {
                            Button(
                                onClick = {
                                    scope.launch {
                                        try {
                                            NetworkClient.createIssue(searchQuery.trim())
                                        } catch (e: Throwable) {
                                            e.printStackTrace()
                                        } finally {
                                            submittedQueries.add(searchQuery.trim())
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .padding(top = 16.dp)
                                    .wrapContentSize()
                            ) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("Предложить добавить ")
                                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(searchQuery.trim()) }
                                    }
                                )
                            }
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
