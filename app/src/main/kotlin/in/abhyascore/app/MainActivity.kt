package `in`.abhyascore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import `in`.abhyascore.app.ui.AbhyasRootApp
import `in`.abhyascore.core.designsystem.AbhyasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AbhyasCoreApp
        setContent {
            val prefs by app.container.preferencesStore.preferencesFlow.collectAsState(
                initial = `in`.abhyascore.app.data.UserPreferences()
            )
            AbhyasTheme(darkTheme = prefs.darkMode) {
                AbhyasRootApp(container = app.container, prefs = prefs)
            }
        }
    }
}
