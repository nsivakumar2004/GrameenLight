package com.grameenlight.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grameenlight.app.ui.theme.*
import com.grameenlight.app.viewmodel.EnergyStats
import com.grameenlight.app.viewmodel.PoleViewModel

/**
 * Energy Goal screen — shows monthly savings, efficiency score, and daytime waste stats.
 */
@Composable
fun EnergyScreen(viewModel: PoleViewModel) {
    val energyStats by viewModel.energyStats.collectAsState()

    // Animate efficiency bar on entry
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animStarted = true }
    val animatedScore by animateFloatAsState(
        targetValue = if (animStarted) energyStats.efficiencyScore.toFloat() else 0f,
        animationSpec = tween(durationMillis = 1000),
        label = "efficiencyScore"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ── Header ────────────────────────────────────────────────────────────
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = "⚡ Energy Goal",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Community savings this month",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // ── Stat Cards Row ────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                EnergyStatCard(
                    modifier = Modifier.weight(1f),
                    value = energyStats.burningInDay.toString(),
                    label = "Burning in Daylight",
                    valueColor = StatusBurning
                )
                EnergyStatCard(
                    modifier = Modifier.weight(1f),
                    value = "₹${energyStats.monthlySavingsInr.toInt()}",
                    label = "Monthly Savings (est.)",
                    valueColor = StatusWorking,
                    highlighted = true
                )
                EnergyStatCard(
                    modifier = Modifier.weight(1f),
                    value = "${String.format("%.1f", energyStats.monthlySavingsKwh)} kWh",
                    label = "Energy Saved",
                    valueColor = Purple
                )
            }

            // ── Efficiency Score Bar ──────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Efficiency Score",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${animatedScore.toInt()}%",
                            fontWeight = FontWeight.ExtraBold,
                            color = StatusWorking,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedScore / 100f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    brush = androidx.compose.ui.graphics.Brush.horizontalGradient(
                                        listOf(GreenDark, GreenPrimary)
                                    )
                                )
                        )
                    }
                }
            }

            // ── Tip Banner ────────────────────────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFF451A03).copy(alpha = 0.4f)
            ) {
                Text(
                    text = "💡 ${energyStats.burningInDay} lamp posts are still burning during daytime. " +
                           "Report them to save energy and reduce the village's electricity bill!",
                    modifier = Modifier.padding(14.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Amber,
                    lineHeight = 20.sp
                )
            }

            // ── Impact Goals ──────────────────────────────────────────────────
            Text(
                text = "Impact Goals",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            ImpactGoalRow(emoji = "🏘️", title = "Smart Villages", subtitle = "Applying IoT concepts through community participation")
            ImpactGoalRow(emoji = "⚡", title = "Energy Efficiency", subtitle = "Reducing electricity waste at the government level")
            ImpactGoalRow(emoji = "🛡️", title = "Public Safety", subtitle = "Ensuring women and children can walk safely at night")
        }
    }
}

@Composable
private fun EnergyStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    valueColor: Color,
    highlighted: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun ImpactGoalRow(emoji: String, title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = emoji, fontSize = 26.sp)
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
