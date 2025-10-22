package ph.edu.auf.emman.yalung.pinpin_act4.model

open class Character(
    var health: Int,
    val maxHealth: Int,
    val attack: Int,
    val defense: Int
) {
    var isBlocking: Boolean = false

    fun applyDamage(amount: Int) {
        val reduced = if (isBlocking) (amount - defense).coerceAtLeast(1) else amount
        health = (health - reduced).coerceAtLeast(0)
    }

    fun heal(amount: Int) {
        health = (health + amount).coerceAtMost(maxHealth)
    }

    fun isAlive(): Boolean = health > 0
}