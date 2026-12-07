package com.pixel.callreminderprototype.application.navigation.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.platform.LocalContext
import com.pixel.callreminderprototype.application.di.RemindoAppContainer
import com.pixel.callreminderprototype.application.navigation.RemindoAppShell

@Preview(showBackground = true, name = "Remindo native app shell")
@Composable
private fun RemindoAppShellPreview() {
    RemindoAppShell(appContainer = RemindoAppContainer(LocalContext.current))
}
