package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.DrinkLog
import com.example.ui.WaterViewModel
import com.example.ui.theme.AccentGold
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.TurqOutline
import com.example.ui.theme.WaterBlue

class MainActivity : ComponentActivity() {
  private val viewModel: WaterViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        Scaffold(
          modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
        ) { innerPadding ->
          HydrationScreen(
            viewModel = viewModel,
            modifier = Modifier.padding(innerPadding)
          )
        }
      }
    }
  }
}

@Composable
fun HydrationScreen(
  viewModel: WaterViewModel,
  modifier: Modifier = Modifier
) {
  val currentIntake by viewModel.currentIntake.collectAsState()
  val dailyGoal by viewModel.dailyGoal.collectAsState()
  val drinkLogs by viewModel.drinkLogs.collectAsState()

  val progress = if (dailyGoal > 0) currentIntake.toFloat() / dailyGoal.toFloat() else 0f
  val isGoalReached = progress >= 1f

  // Standard predefined quick goals
  val predefinedGoals = listOf(1500, 2000, 2500, 3000)

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(24.dp)
  ) {
    // Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column {
        Text(
          text = "Hydro Tracker",
          style = MaterialTheme.typography.headlineMedium.copy(
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 0.5.sp
          )
        )
        Text(
          text = "Restez hydraté au quotidien",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
          )
        )
      }

      // Quick visual reward trophy
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(CircleShape)
          .background(
            if (isGoalReached) AccentGold.copy(alpha = 0.15f)
            else MaterialTheme.colorScheme.surfaceVariant
          )
          .border(
            width = 1.dp,
            color = if (isGoalReached) AccentGold else TurqOutline,
            shape = CircleShape
          ),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.EmojiEvents,
          contentDescription = "Trophée de réussite",
          tint = if (isGoalReached) AccentGold else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
          modifier = Modifier.size(22.dp)
        )
      }
    }

    // Circular Progress Section with beautiful animation
    Box(
      modifier = Modifier
        .size(240.dp)
        .padding(12.dp),
      contentAlignment = Alignment.Center
    ) {
      AnimatedCircularProgress(
        progress = progress,
        modifier = Modifier.fillMaxSize().testTag("progress_circle")
      )

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
      ) {
        Icon(
          imageVector = if (isGoalReached) Icons.Default.EmojiEvents else Icons.Default.WaterDrop,
          contentDescription = null,
          tint = if (isGoalReached) AccentGold else WaterBlue,
          modifier = Modifier
            .size(36.dp)
            .padding(bottom = 4.dp)
        )
        
        Text(
          text = "$currentIntake",
          style = MaterialTheme.typography.displayMedium.copy(
            fontWeight = FontWeight.ExtraBold,
            color = if (isGoalReached) AccentGold else MaterialTheme.colorScheme.onBackground
          )
        )
        
        Text(
          text = "ml / $dailyGoal ml",
          style = MaterialTheme.typography.bodyMedium.copy(
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            fontWeight = FontWeight.Medium
          )
        )

        Spacer(modifier = Modifier.height(6.dp))

        val percentage = (progress * 100).toInt()
        Text(
          text = "$percentage%",
          style = MaterialTheme.typography.labelLarge.copy(
            color = if (isGoalReached) AccentGold else MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
          ),
          modifier = Modifier
            .background(
              color = (if (isGoalReached) AccentGold else MaterialTheme.colorScheme.primary).copy(alpha = 0.1f),
              shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
        )
      }
    }

    // Congratulatory message when goal is completed
    AnimatedVisibility(
      visible = isGoalReached,
      enter = fadeIn() + scaleIn(),
      exit = fadeOut() + scaleOut()
    ) {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("congrats_card"),
        colors = CardDefaults.cardColors(
          containerColor = AccentGold.copy(alpha = 0.1f)
        ),
        border = borderStroke(1.dp, AccentGold.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
      ) {
        Row(
          modifier = Modifier.padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = AccentGold,
            modifier = Modifier.size(28.dp)
          )
          Spacer(modifier = Modifier.width(12.dp))
          Text(
            text = "Objectif atteint ! Félicitations 🎉",
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.Bold,
              color = AccentGold
            ),
            textAlign = TextAlign.Center
          )
        }
      }
    }

    // Main Control Buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Primary Turquoise Add Button
      Button(
        onClick = { viewModel.addWater(250) },
        modifier = Modifier
          .weight(1.5f)
          .height(56.dp)
          .testTag("add_250_button"),
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "+ 250 ml",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
          )
        }
      }

      // Reset Button
      OutlinedButton(
        onClick = { viewModel.resetIntake() },
        modifier = Modifier
          .weight(1f)
          .height(56.dp)
          .testTag("reset_button"),
        colors = ButtonDefaults.outlinedButtonColors(
          contentColor = MaterialTheme.colorScheme.error
        ),
        border = borderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Réinitialiser",
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Reset",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
          )
        }
      }
    }

    // Goal quick selector
    Column(
      modifier = Modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = "Objectif quotidien",
        style = MaterialTheme.typography.titleSmall.copy(
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        predefinedGoals.forEach { goalOption ->
          val isSelected = dailyGoal == goalOption
          Box(
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .clip(RoundedCornerShape(12.dp))
              .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                else MaterialTheme.colorScheme.surfaceVariant
              )
              .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else TurqOutline,
                shape = RoundedCornerShape(12.dp)
              )
              .clickable { viewModel.updateGoal(goalOption) }
              .testTag("goal_option_${goalOption}"),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = if (goalOption >= 1000) "${goalOption / 1000.0}L" else "${goalOption}ml",
              style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
              )
            )
          }
        }
      }
    }

    // Today's History Log
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Historique d'aujourd'hui",
            style = MaterialTheme.typography.titleSmall.copy(
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
            )
          )
        }
        
        Text(
          text = "${drinkLogs.size} verres",
          style = MaterialTheme.typography.bodySmall.copy(
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
          )
        )
      }

      if (drinkLogs.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .border(1.dp, TurqOutline, RoundedCornerShape(16.dp)),
          contentAlignment = Alignment.Center
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Opacity,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
              modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = "Aucune boisson enregistrée aujourd'hui",
              style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                fontWeight = FontWeight.Medium
              ),
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Buvez de l'eau et appuyez sur + 250 ml pour commencer !",
              style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
              ),
              textAlign = TextAlign.Center
            )
          }
        }
      } else {
        LazyColumn(
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(drinkLogs, key = { it.id }) { log ->
            DrinkLogItem(
              log = log,
              onDelete = { viewModel.deleteLog(log) }
            )
          }
        }
      }
    }
  }
}

@Composable
fun DrinkLogItem(
  log: DrinkLog,
  onDelete: () -> Unit
) {
  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("log_item_${log.id}"),
    colors = CardDefaults.cardColors(
      containerColor = MaterialTheme.colorScheme.surface
    ),
    border = borderStroke(1.dp, TurqOutline),
    shape = RoundedCornerShape(14.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(WaterBlue.copy(alpha = 0.1f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.LocalDrink,
            contentDescription = null,
            tint = WaterBlue,
            modifier = Modifier.size(18.dp)
          )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
          Text(
            text = "+ ${log.amountMl} ml",
            style = MaterialTheme.typography.bodyLarge.copy(
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
          )
          Text(
            text = "Enregistré à ${log.timestamp}",
            style = MaterialTheme.typography.bodySmall.copy(
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
          )
        }
      }

      IconButton(
        onClick = onDelete,
        modifier = Modifier.testTag("delete_log_${log.id}")
      ) {
        Icon(
          imageVector = Icons.Default.DeleteOutline,
          contentDescription = "Supprimer l'enregistrement",
          tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

@Composable
fun AnimatedCircularProgress(
  progress: Float,
  modifier: Modifier = Modifier
) {
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "WaterProgress"
  )

  val primaryColor = MaterialTheme.colorScheme.primary
  val secondaryColor = MaterialTheme.colorScheme.secondary
  val outlineColor = MaterialTheme.colorScheme.outline

  Canvas(modifier = modifier) {
    val strokeWidth = 14.dp.toPx()
    val centerOffset = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)
    val radius = (size.minDimension - strokeWidth) / 2f

    // Draw track
    drawCircle(
      color = outlineColor.copy(alpha = 0.2f),
      radius = radius,
      center = centerOffset,
      style = Stroke(width = strokeWidth)
    )

    // Draw active arc with clean gradient
    val arcSize = radius * 2f
    val topLeftOffset = androidx.compose.ui.geometry.Offset(centerOffset.x - radius, centerOffset.y - radius)

    drawArc(
      brush = Brush.sweepGradient(
        colors = listOf(secondaryColor, primaryColor, secondaryColor)
      ),
      startAngle = -90f,
      sweepAngle = animatedProgress * 360f,
      useCenter = false,
      topLeft = topLeftOffset,
      size = androidx.compose.ui.geometry.Size(arcSize, arcSize),
      style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
    )
  }
}

// Utility function to support standard border outline gracefully
fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) =
  androidx.compose.foundation.BorderStroke(width, color)

