package com.example.rivercrossing

enum class Bank { LEFT, RIGHT }

enum class Entity(val label: String, val emoji: String, val isRower: Boolean = false) {
    MAN("Man", "🧑🏽‍🌾", isRower = true),
    LION("Lion", "🦁"),
    LAMB("Lamb", "🐑"),
    GRASS("Grass", "🌾")
}

enum class GameStatus {
    IN_PROGRESS,
    WON,
    LOST_LION_ATE_LAMB,
    LOST_LAMB_ATE_GRASS,
    PAUSED
}

data class GameState(
    val leftBank: Set<Entity> = Entity.entries.toSet(),
    val rightBank: Set<Entity> = emptySet(),
    val boatPassengers: Set<Entity> = emptySet(),
    val boatSide: Bank = Bank.LEFT,
    val moves: Int = 0,
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val statusMessage: String = "Tap characters on the active bank to board the boat."
)
