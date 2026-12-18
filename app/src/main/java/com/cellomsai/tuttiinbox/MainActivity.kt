package com.cellomsai.tuttiinbox

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.cellomsai.tuttiinbox.ui.TuttiInboxNavHost
import com.cellomsai.tuttiinbox.ui.theme.TuttiInboxTheme

/** アプリ唯一の Activity。画面遷移は [TuttiInboxNavHost] が担う。 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as TuttiInboxApp).container
        setContent {
            TuttiInboxTheme {
                TuttiInboxNavHost(container = container)
            }
        }
    }
}
