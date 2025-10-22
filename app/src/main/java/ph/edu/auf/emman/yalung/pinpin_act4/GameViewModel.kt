package ph.edu.auf.emman.yalung.pinpin_act4.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import ph.edu.auf.emman.yalung.pinpin_act4.model.*
import kotlin.random.Random

class GameViewModel : ViewModel() {

    val player = Player()
    val enemy = Enemy()

    val playerHealth = MutableStateFlow(player.health)
    val enemyHealth = MutableStateFlow(enemy.health)

    val playerAttackRemaining = MutableStateFlow(0L)
    val playerBlockRemaining = MutableStateFlow(0L)
    val playerHealRemaining = MutableStateFlow(0L)

    val enemyAttackRemaining = MutableStateFlow(0L)
    val enemyBlockRemaining = MutableStateFlow(0L)
    val enemyHealRemaining = MutableStateFlow(0L)

    val combatLog = MutableStateFlow<List<String>>(emptyList())
    val isGameOver = MutableStateFlow(false)

    private val jobs = mutableListOf<Job>()

    private val attackSkill = Skill("attack", "Attack", 3000)
    private val blockSkill = Skill("block", "Block", 5000)
    private val healSkill = Skill("heal", "Heal", 10000)

    init {
        startAllSkillLoops()
    }

    private fun startAllSkillLoops() {
        startSkillLoop(player, enemy, attackSkill, playerAttackRemaining, ::playerAttack)
        startSkillLoop(player, enemy, blockSkill, playerBlockRemaining, ::playerBlock)
        startSkillLoop(player, enemy, healSkill, playerHealRemaining, ::playerHeal)

        startSkillLoop(enemy, player, attackSkill, enemyAttackRemaining, ::enemyAttack)
        startSkillLoop(enemy, player, blockSkill, enemyBlockRemaining, ::enemyBlock)
        startSkillLoop(enemy, player, healSkill, enemyHealRemaining, ::enemyHeal)
    }

    private fun startSkillLoop(
        user: Character,
        target: Character,
        skill: Skill,
        cooldownFlow: MutableStateFlow<Long>,
        action: () -> Unit
    ) {
        val job = viewModelScope.launch {
            while (user.isAlive() && target.isAlive()) {
                cooldownFlow.value = skill.cooldownMs
                while (cooldownFlow.value > 0 && user.isAlive() && target.isAlive()) {
                    delay(100)
                    cooldownFlow.value -= 100
                }
                if (!user.isAlive() || !target.isAlive()) break
                action()
                checkGameOver()
            }
        }
        jobs.add(job)
    }

    private fun playerAttack() = performAttack(player, enemy, "Pikachu")
    private fun enemyAttack() = performAttack(enemy, player, "Charmander")

    private fun performAttack(attacker: Character, target: Character, label: String) {
        val isCritical = Random.nextDouble() < 0.2
        val base = Random.nextInt(attacker.attack / 2, attacker.attack + 1)
        val damage = if (isCritical) base * 2 else base
        target.applyDamage(damage)
        updateHealth()
        log("$label attacks for $damage${if (isCritical) " (CRITICAL!)" else ""}")
    }

    private fun playerBlock() {
        player.isBlocking = true
        log("Pikachu is blocking")
        viewModelScope.launch {
            delay(2000)
            player.isBlocking = false
        }
    }

    private fun enemyBlock() {
        enemy.isBlocking = true
        log("Charmander is blocking")
        viewModelScope.launch {
            delay(2000)
            enemy.isBlocking = false
        }
    }

    private fun playerHeal() {
        val amount = Random.nextInt(5, 10)
        player.heal(amount)
        updateHealth()
        log("Pikachu heals for $amount")
    }

    private fun enemyHeal() {
        val amount = Random.nextInt(5, 10)
        enemy.heal(amount)
        updateHealth()
        log("Charmander heals for $amount")
    }

    private fun updateHealth() {
        playerHealth.value = player.health
        enemyHealth.value = enemy.health
    }

    private fun log(message: String) {
        combatLog.value = listOf(message) + combatLog.value.take(20)
    }

    private fun checkGameOver() {
        if (!player.isAlive() || !enemy.isAlive()) {
            stopAllTimers()
            isGameOver.value = true
            val winner = if (player.isAlive()) "Pikachu wins!" else "Charmander wins!"
            log("🏁 Battle Over! $winner")
        }
    }

    fun resetGame() {
        stopAllTimers()
        player.health = player.maxHealth
        enemy.health = enemy.maxHealth
        updateHealth()
        combatLog.value = emptyList()
        isGameOver.value = false
        jobs.clear()
        startAllSkillLoops()
    }

    fun stopAllTimers() {
        jobs.forEach { it.cancel() }
    }
}