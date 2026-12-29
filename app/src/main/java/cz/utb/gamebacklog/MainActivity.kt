package cz.utb.gamebacklog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.utb.gamebacklog.ui.navigation.AppNavigation
import cz.utb.gamebacklog.ui.theme.GameBacklogTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GameBacklogTheme {
                AppNavigation()
            }
        }
    }
}
