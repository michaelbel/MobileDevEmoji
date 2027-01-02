@file:OptIn(ExperimentalComposeUiApi::class)

package org.michaelbel.mobiledevemoji.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.michaelbel.mobiledevemoji.data.GITHUB_URL
import org.michaelbel.mobiledevemoji.data.TELEGRAM_URL
import org.michaelbel.mobiledevemoji.ui.theme.ClearRes
import org.michaelbel.mobiledevemoji.ui.theme.GithubIconRes
import org.michaelbel.mobiledevemoji.ui.theme.SearchRes
import org.michaelbel.mobiledevemoji.ui.theme.TelegramIconRes
import kotlin.time.Duration.Companion.seconds

@Composable
fun SearchWidget(
    query: TextFieldValue,
    hints: List<String>,
    onQueryChanged: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    var hintIndex by remember(hints) { mutableIntStateOf(0) }

    if (query.text.isEmpty() && hints.size > 1) {
        LaunchedEffect(hints) {
            while (true) {
                delay(3.seconds)
                hintIndex = (hintIndex + 1) % hints.size
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChanged,
            modifier = Modifier
                .widthIn(max = 888.dp)
                .fillMaxWidth()
                .dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(radius = 6.dp, color = Color.Black.copy(alpha = 0.18F))
                )
                .focusRequester(focusRequester),
            leadingIcon = {
                Icon(
                    painter = painterResource(SearchRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground
                )
            },
            trailingIcon = {
                AnimatedContent(
                    targetState = query.text.isEmpty(),
                    contentAlignment = Alignment.CenterEnd,
                    transitionSpec = {
                        val enter = fadeIn(tween(160)) + scaleIn(tween(160), initialScale = 0.9F)
                        val exit = fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.9F)
                        (enter togetherWith exit).using(SizeTransform(clip = false) { _, _ -> tween(180) })
                    }
                ) { isEmpty ->
                    when {
                        isEmpty -> {
                            Row {
                                val uriHandler = LocalUriHandler.current

                                IconButton(
                                    onClick = { uriHandler.openUri(GITHUB_URL) },
                                    modifier = Modifier
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .onPointerEvent(PointerEventType.Press) { uriHandler.openUri(GITHUB_URL) }
                                ) {
                                    Icon(
                                        painter = painterResource(GithubIconRes),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onBackground
                                    )
                                }

                                IconButton(
                                    onClick = { uriHandler.openUri(TELEGRAM_URL) },
                                    modifier = Modifier
                                        .pointerHoverIcon(PointerIcon.Hand)
                                        .onPointerEvent(PointerEventType.Press) { uriHandler.openUri(TELEGRAM_URL) }
                                ) {
                                    Icon(
                                        painter = painterResource(TelegramIconRes),
                                        contentDescription = null,
                                        tint = Color.Unspecified
                                    )
                                }
                            }
                        }
                        else -> {
                            IconButton(
                                onClick = {
                                    onQueryChanged(TextFieldValue())
                                    focusRequester.requestFocus()
                                },
                                modifier = Modifier.pointerHoverIcon(PointerIcon.Hand)
                            ) {
                                Icon(
                                    painter = painterResource(ClearRes),
                                    contentDescription = "Clear search",
                                    tint = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }
            },
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                unfocusedIndicatorColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent
            ),
            placeholder = {
                Crossfade(
                    targetState = hints.getOrNull(hintIndex).orEmpty(),
                    animationSpec = tween(250)
                ) { hint ->
                    Text(
                        text = hint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            singleLine = true
        )
    }
}
