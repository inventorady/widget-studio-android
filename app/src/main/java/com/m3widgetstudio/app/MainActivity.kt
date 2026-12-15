package com.m3widgetstudio.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.m3widgetstudio.app.ui.navigation.M3WidgetStudioRoot

class MainActivity : ComponentActivity() {

    private var deepLinkWidgetId by mutableStateOf<String?>(null)
    private var deepLinkAppWidgetId by mutableStateOf<Int?>(null)
    private var deepLinkFolderId by mutableStateOf<String?>(null)
    private var openFolderStudio by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        parseIntent(intent)
        setContent {
            M3WidgetStudioRoot(
                initialWidgetId = deepLinkWidgetId,
                initialAppWidgetId = deepLinkAppWidgetId,
                initialFolderId = deepLinkFolderId,
                openFolderStudio = openFolderStudio,
                onDeepLinkHandled = {
                    deepLinkWidgetId = null
                    deepLinkAppWidgetId = null
                    deepLinkFolderId = null
                    openFolderStudio = false
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        parseIntent(intent)
    }

    private fun parseIntent(intent: Intent?) {
        val raw = intent?.getStringExtra(EXTRA_WIDGET_ID)?.trim()
        val awId = intent?.getIntExtra(EXTRA_APP_WIDGET_ID, -1) ?: -1
        val fldId = intent?.getStringExtra(EXTRA_FOLDER_ID)?.trim()
        deepLinkWidgetId = raw?.takeIf { ID_REGEX.matches(it) }
        deepLinkAppWidgetId = awId.takeIf { it > 0 }
        deepLinkFolderId = fldId?.takeIf { ID_REGEX.matches(it) }
        openFolderStudio = intent?.action == ACTION_OPEN_FOLDER_STUDIO || !deepLinkFolderId.isNullOrBlank()
    }

    companion object {
        const val EXTRA_WIDGET_ID = "extra_widget_id"
        const val EXTRA_APP_WIDGET_ID = "extra_app_widget_id"
        const val EXTRA_FOLDER_ID = "extra_folder_id"
        const val ACTION_OPEN_FOLDER_STUDIO = "com.m3widgetstudio.OPEN_FOLDER_STUDIO"
        private val ID_REGEX = Regex("^[A-Za-z0-9_-]{1,64}$")
    }
}
