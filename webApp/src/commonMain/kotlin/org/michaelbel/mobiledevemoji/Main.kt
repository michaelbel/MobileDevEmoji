package org.michaelbel.mobiledevemoji

import androidx.compose.ui.window.ComposeViewport
import org.jetbrains.compose.resources.configureWebResources
import org.michaelbel.mobiledevemoji.ui.theme.AppTheme

fun main() {
    configureWebResources {
        resourcePathMapping { path -> "./$path" }
    }
    ComposeViewport(
        viewportContainerId = "ComposeTarget"
    ) {
        AppTheme {
            MainContent()
        }
    }
}
