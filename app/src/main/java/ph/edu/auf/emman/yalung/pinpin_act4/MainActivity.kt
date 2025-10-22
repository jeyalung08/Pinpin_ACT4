package ph.edu.auf.emman.yalung.pinpin_act4

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import ph.edu.auf.emman.yalung.pinpin_act4.ui.GameScreen
import ph.edu.auf.emman.yalung.pinpin_act4.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    GameScreen(viewModel)
                }
            }
        }
    }
}