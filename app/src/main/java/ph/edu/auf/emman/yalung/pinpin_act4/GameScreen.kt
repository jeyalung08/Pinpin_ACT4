package ph.edu.auf.emman.yalung.pinpin_act4.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ph.edu.auf.emman.yalung.pinpin_act4.R
import ph.edu.auf.emman.yalung.pinpin_act4.viewmodel.GameViewModel

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val playerHealth = viewModel.playerHealth.collectAsState().value
    val enemyHealth = viewModel.enemyHealth.collectAsState().value
    val combatLog = viewModel.combatLog.collectAsState().value
    val isGameOver = viewModel.isGameOver.collectAsState().value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("🎮 Pokémon Battle", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))
        CharacterCard("Pikachu", playerHealth, R.drawable.pikachu)
        CooldownRow(
            attack = viewModel.playerAttackRemaining.collectAsState().value,
            block = viewModel.playerBlockRemaining.collectAsState().value,
            heal = viewModel.playerHealRemaining.collectAsState().value
        )

        Spacer(Modifier.height(24.dp))
        CharacterCard("Charmander", enemyHealth, R.drawable.charmander)
        CooldownRow(
            attack = viewModel.enemyAttackRemaining.collectAsState().value,
            block = viewModel.enemyBlockRemaining.collectAsState().value,
            heal = viewModel.enemyHealRemaining.collectAsState().value
        )

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { viewModel.resetGame() },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("🔄 Reset Game")
        }

        Spacer(Modifier.height(24.dp))
        if (isGameOver) {
            Text("🏁 Battle Over!", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
        }

        Text("📜 Combat Log", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(combatLog) { log ->
                Text("• $log", fontSize = 14.sp)
            }
        }
    }
}

@Composable
fun CharacterCard(name: String, health: Int, imageResId: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painter = painterResource(id = imageResId),
            contentDescription = "$name avatar",
            modifier = Modifier.size(96.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text("$name HP: $health", style = MaterialTheme.typography.titleMedium)
        LinearProgressIndicator(
            progress = health / 100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        )
    }
}

@Composable
fun CooldownRow(attack: Long, block: Long, heal: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        CooldownItem("Attack", attack, Icons.Default.Bolt)
        CooldownItem("Block", block, Icons.Default.Shield)
        CooldownItem("Heal", heal, Icons.Default.Healing)
    }
}

@Composable
fun CooldownItem(label: String, timeMs: Long, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label)
        Text("$label: ${String.format("%.1f", timeMs / 1000.0)}s")
    }
}

fun Double.format(digits: Int): String = "%.${digits}f".format(this)