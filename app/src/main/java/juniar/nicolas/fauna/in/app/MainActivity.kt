package juniar.nicolas.fauna.`in`.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import juniar.nicolas.fauna.`in`.app.presentation.navigation.FaunaApp
import juniar.nicolas.fauna.`in`.app.presentation.theme.FaunaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as FaunaApplication).container

        setContent {
            FaunaTheme {
                FaunaApp(appContainer = appContainer)
            }
        }
    }
}
