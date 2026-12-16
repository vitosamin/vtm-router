package tm.vitosamin.router

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import tm.vitosamin.router.ui.VtmRouterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VtmRouterTheme {
                RouterApp()
            }
        }
    }
}
