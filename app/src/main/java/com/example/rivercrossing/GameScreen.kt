package com.example.rivercrossing

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RiverCrossingApp(onQuitApp: () -> Unit) {
    var state by remember { mutableStateOf(GameState()) }
    var showQuitConfirm by remember { mutableStateOf(false) }

    fun toggleEntity(entity:_Entity) {
        if (state.status != GameStatus.IN_PROGRESS) return

        val activeBank = if (state.boatSide == Bank.LEFT) state.leftBank else state.rightBank

        if (state.boatPassengers.contains(entity)) {
            val updatedBoat = state.boatPassengers - entity
            val updatedBank = activeBank + entity
            state = if (state.boatSide == Bank.LEFT) {
                state.copy(boatPassengers = updatedBoat, leftBank = updatedBank)
            } else {
                state.copy(boatPassengers = updatedBoat, rightBank = updatedBank)
            }
        } else if (activeBank.contains(entity)) {
            if (state.boatPassengers.size >= 2) {
                state = state.copy(statusMessage = "Boat is full! Max 2 allowed.")
                return
            }
            val updatedBoat = state.boatPassengers + entity
            val updatedBank = activeBank - entity
            state = if (state.boatSide == Bank.LEFT) {
                state.copy(
                    boatPassengers = updatedBoat,
                    leftBank = updatedBank,
                    statusMessage = "${entity.label} boarded the boat."
                )
            } else {
                state.copy(
                    boatPassengers = updatedBoat,
                    rightBank = updatedBank,
                    statusMessage = "${entity.label} boarded the boat."
                )
            }
        } else {
            state = state.copy(statusMessage = "Boat is on the ${state.boatSide.name} bank!")
        }
    }

    fun rowBoat() {
        if (state.status != GameStatus.IN_PROGRESS) return

        if (!state.boatPassengers.contains(Entity.MAN)) {
            state = state.copy(statusMessage = "The Man must be in the boat to row!")
            return
        }

        val departingBank = if (state.boatSide == Bank.LEFT) state.leftBank else state.rightBank
        if (!departingBank.contains(Entity.MAN)) {
            if (departingBank.contains(Entity.LION) && departingBank.contains(Entity.LAMB)) {
                state = state.copy(
                    status = GameStatus.LOST_LION_ATE_LAMB,
                    statusMessage = "Oh no! You left the Lion alone with the Lamb!"
                )
                return
            }
            if (departingBank.contains(Entity.LAMB) && departingBank.contains(Entity.GRASS)) {
                state = state.copy(
                    status = GameStatus.LOST_LAMB_ATE_GRASS,
                    statusMessage = "Oh no! You left the Lamb alone with the Grass!"
                )
                return
            }
        }

        val nextSide = if (state.boatSide == Bank.LEFT) Bank.RIGHT else Bank.LEFT
        val newLeft = if (nextSide == Bank.LEFT) state.leftBank + state.boatPassengers else state.leftBank
        val newRight = if (nextSide == Bank.RIGHT) state.rightBank + state.boatPassengers else state.rightBank
        val nextMoves = state.moves + 1
        val isWin = newRight.containsAll(Entity.entries)

        state = state.copy(
            leftBank = newLeft,
            rightBank = newRight,
            boatPassengers = emptySet(),
            boatSide = nextSide,
            moves = nextMoves,
            status = if (isWin) GameStatus.WON else GameStatus.IN_PROGRESS,
            statusMessage = if (isWin) {
                "Victory! Everyone crossed safely in $nextMoves trips!"
            } else {
                "Arrived at ${nextSide.name} bank. Select next passenger."
            }
        )
    }
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "River Crossing",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Trips: ${state.moves}",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { state = state.copy(status = GameStatus.PAUSED) },
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("Stop / Pause")
                    }
                    FilledTonalButton(
                        onClick = { state = GameState() },
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("Restart")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = state.statusMessage,
                    modifier = Modifier.padding(12.dp),
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BankColumn(
                    title = "START\n(Left)",
                    entities = state.leftBank,
                    isActive = state.boatSide == Bank.LEFT,
                    onEntityClick = { entity -> toggleEntity(entity) },
                    modifier = Modifier.weight(1f)
                )

                RiverArea(
                    boatSide = state.boatSide,
                    passengers = state.boatPassengers,
                    onPassengerClick = { entity -> toggleEntity(entity) },
                    modifier = Modifier
                        .weight(1.3f)
                        .fillMaxHeight()
                        .padding(horizontal = 8.dp)
                )

                BankColumn(
                    title = "GOAL\n(Right)",
                    entities = state.rightBank,
                    isActive = state.boatSide == Bank.RIGHT,
                    onEntityClick = { entity -> toggleEntity(entity) },
                    modifier = Modifier.weight(1f)
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { rowBoat() },
                    enabled = state.status == GameStatus.IN_PROGRESS && state.boatPassengers.contains(Entity.MAN),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (state.boatSide == Bank.LEFT) {
                            "Row Across to Right ➔"
                        } else {
                            "⬅ Row Back to Left"
                        },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = { showQuitConfirm = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Quit Game", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
    if (state.status != GameStatus.IN_PROGRESS) {
        val (title, body) = when (state.status) {
            GameStatus.WON -> "🎉 You Won!" to "All characters crossed safely in ${state.moves} trips."
            GameStatus.LOST_LION_ATE_LAMB -> "💀 Game Over" to "The Lion ate the Lamb while the Man was away!"
            GameStatus.LOST_LAMB_ATE_GRASS -> "💀 Game Over" to "The Lamb ate the Grass Bundle while the Man was away!"
            GameStatus.PAUSED -> "⏸ Game Stopped" to "Game is paused. Choose an option below."
            else -> "" to ""
        }

        AlertDialog(
            onDismissRequest = {
                if (state.status == GameStatus.PAUSED) {
                    state = state.copy(status = GameStatus.IN_PROGRESS)
                }
            },
            title = { Text(title, fontWeight = FontWeight.Bold) },
            text = { Text(body) },
            confirmButton = {
                Button(onClick = { state = GameState() }) {
                    Text("Play Again / Restart")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.status == GameStatus.PAUSED) {
                        TextButton(onClick = { state = state.copy(status = GameStatus.IN_PROGRESS) }) {
                            Text("Resume")
                        }
                    }
                    TextButton(onClick = onQuitApp) {
                        Text("Quit", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        )
    }

    if (showQuitConfirm) {
        AlertDialog(
            onDismissRequest = { showQuitConfirm = false },
            title = { Text("Quit Game?") },
            text = { Text("Are you sure you want to stop and exit the application?") },
            confirmButton = {
                Button(
                    onClick = onQuitApp,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Quit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuitConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
@Composable
private fun BankColumn(
    title: String,
    entities: Set<Entity>,
    isActive: Boolean,
    onEntityClick: (Entity) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isActive) Color(0xFFC8E6C9) else Color(0xFFE8F5E9))
            .border(
                width = if (isActive) 2.dp else 1.dp,
                color = if (isActive) Color(0xFF2E7D32) else Color(0xFFA5D6A7),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            color = Color(0xFF1B5E20)
        )
        HorizontalDivider(color = Color(0xFFA5D6A7))

        Entity.entries.filter { entities.contains(it) }.forEach { entity ->
            CharacterChip(
                entity = entity,
                onClick = { onEntityClick(entity) }
            )
        }
    }
}

@Composable
private fun RiverArea(
    boatSide: Bank,
    passengers: Set<Entity>,
    onPassengerClick: (Entity) -> Unit,
    modifier: Modifier = Modifier
) {
    val boatAlignmentBias by animateFloatAsState(
        targetValue = if (boatSide == Bank.LEFT) -0.85f else 0.85f,
        animationSpec = tween(durationMillis = 450),
        label = "boatPosition"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF4FC3F7), Color(0xFF0288D1))
                )
            )
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (boatAlignmentBias * 14).dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF6D4C41))
                .border(2.dp, Color(0xFFFFCA28), RoundedCornerShape(20.dp))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "🚣 BOAT (${passengers.size}/2)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
            if (passengers.isEmpty()) {
                Text(
                    text = "Empty\n(Tap bank)",
                    color = Color(0xFFD7CCC8),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                passengers.forEach { passenger ->
                    CharacterChip(
                        entity = passenger,
                        onClick = { onPassengerClick(passenger) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CharacterChip(
    entity: Entity,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = entity.emoji, fontSize = 22.sp)
        }
        Text(
            text = entity.label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
    }
}
