package `in`.abhyascore.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import `in`.abhyascore.app.ui.AbhyasRootApp
import `in`.abhyascore.core.designsystem.AbhyasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as AbhyasCoreApp
        setContent {
            // Emit null until DataStore resolves so returning users never see an Onboarding flash.
            val prefs by app.container.preferencesStore.preferencesFlow.collectAsState(initial = null)
            AbhyasTheme(darkTheme = prefs?.darkMode ?: false) {
                val loadedPrefs = prefs
                if (loadedPrefs == null) {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        Box(modifier = Modifier.fillMaxSize())
                    }
                } else {
                    AbhyasRootApp(container = app.container, prefs = loadedPrefs)
                }
            }
        }
    }
}
