package org.michaelbel.mobiledevemoji.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import org.michaelbel.mobiledevemoji.data.Emoji
import org.michaelbel.mobiledevemoji.svg.ThumbnailLoader

data class EmojiIconState(
    val emoji: Emoji,
    val sizePx: Int,
    val mobile: Boolean,
    val selected: Boolean,
    val onClick: (Emoji, ImageBitmap) -> Unit
)

@Composable
fun EmojiIcon(
    state: EmojiIconState,
    loader: ThumbnailLoader
) {
    val path = state.emoji.path
    var thumbnail by remember(path, state.sizePx, loader) {
        mutableStateOf(loader.cached(path, state.sizePx))
    }
    if (thumbnail == null) {
        LaunchedEffect(path, state.sizePx, loader) {
            thumbnail = loader.load(path, state.sizePx)
        }
    }

    val interactions = if (state.mobile) null else remember { MutableInteractionSource() }
    val modifier = when (interactions) {
        null -> Modifier.aspectRatio(1F)
        else -> {
            val hovered by interactions.collectIsHoveredAsState()
            val scale by animateFloatAsState(
                targetValue = if (hovered || state.selected) 1.04F else 1F,
                animationSpec = tween(durationMillis = 100, easing = LinearEasing)
            )
            Modifier
                .wrapContentWidth()
                .padding(vertical = 4.dp)
                .size(100.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    shape = RoundedCornerShape(24.dp)
                    clip = true
                }
        }
    }

    val bitmap = thumbnail
    when (bitmap) {
        null -> {
            Box(
                modifier = if (state.mobile) modifier else modifier.background(Color.DarkGray)
            )
        }
        else -> {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                modifier = modifier.clickable(
                    interactionSource = interactions,
                    indication = null,
                    onClick = { state.onClick(state.emoji, bitmap) }
                ),
                contentScale = ContentScale.Crop
            )
        }
    }
}
