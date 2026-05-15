package com.grameenlight.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grameenlight.app.model.Pole
import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.ui.components.ReportBottomSheet
import com.grameenlight.app.ui.theme.*
import com.grameenlight.app.viewmodel.PoleViewModel

/**
 * Pole Map screen — shows all lamp posts on a simulated village map canvas.
 * Tapping a pole shows the info panel and allows status reporting.
 */
@Composable
fun PoleMapScreen(viewModel: PoleViewModel) {
    val poles by viewModel.poles.collectAsState()
    val selectedPole by viewModel.selectedPole.collectAsState()
    val lastComplaintId by viewModel.lastComplaintId.collectAsState()
    var showReportSheet by remember { mutableStateOf(false) }

    // Show bottom sheet for quick report
    if (showReportSheet && selectedPole != null) {
        ReportBottomSheet(
            pole = selectedPole!!,
            onDismiss = {
                showReportSheet = false
                viewModel.clearLastComplaintId()
            },
            onSubmit = { newStatus ->
                viewModel.reportPole(selectedPole!!, newStatus)
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Map Canvas ───────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            VillageMapCanvas(
                poles = poles,
                selectedPoleId = selectedPole?.id,
                onPoleClick = { pole ->
                    viewModel.selectPole(if (pole.id == selectedPole?.id) null else pole)
                }
            )
            // Village label
            Text(
                text = "📍 Nayagaon Village  (${poles.size} poles)",
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // ── Legend ───────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PoleStatus.entries.forEach { status ->
                val color = poleStatusColor(status)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        drawCircle(color = color)
                    }
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = status.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))

        // ── Selected Pole Info Panel ─────────────────────────────────────────
        if (selectedPole != null) {
            PoleInfoPanel(
                pole = selectedPole!!,
                onReportClick = { showReportSheet = true }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tap any pole on the map to view details & report",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ── Complaint ID Toast ────────────────────────────────────────────────
        lastComplaintId?.let { cid ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = StatusWorking.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("✅ Complaint filed: ", fontWeight = FontWeight.SemiBold)
                    Text(
                        text = cid,
                        fontWeight = FontWeight.ExtraBold,
                        color = Amber,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}

/**
 * Custom Canvas composable that draws the village map grid and pole dots.
 */
@Composable
fun VillageMapCanvas(
    poles: List<Pole>,
    selectedPoleId: String?,
    onPoleClick: (Pole) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
    ) {
        val w = constraints.maxWidth.toFloat()
        val h = constraints.maxHeight.toFloat()

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Draw road grid
            drawRoadGrid(w, h)
        }

        // Draw interactive pole dots as composable buttons over the canvas
        poles.forEach { pole ->
            val px = pole.gridX * w
            val py = pole.gridY * h
            val color = poleStatusColor(pole.status)
            val isSelected = pole.id == selectedPoleId

            Box(
                modifier = Modifier
                    .offset(
                        x = (px / w * maxWidth.value).dp - 8.dp,
                        y = (py / h * maxHeight.value).dp - 8.dp
                    )
                    .size(if (isSelected) 20.dp else 14.dp)
                    .clip(RoundedCornerShape(50))
                    .background(color)
                    .clickable { onPoleClick(pole) }
            )
        }
    }
}

private fun DrawScope.drawRoadGrid(w: Float, h: Float) {
    val roadColor = Color.Black.copy(alpha = 0.08f)
    val roadWidth = 18f
    // Horizontal roads
    drawLine(roadColor, Offset(0f, h * 0.35f), Offset(w, h * 0.35f), roadWidth)
    drawLine(roadColor, Offset(0f, h * 0.65f), Offset(w, h * 0.65f), roadWidth)
    // Vertical roads
    drawLine(roadColor, Offset(w * 0.30f, 0f), Offset(w * 0.30f, h), roadWidth)
    drawLine(roadColor, Offset(w * 0.60f, 0f), Offset(w * 0.60f, h), roadWidth)
}

@Composable
private fun PoleInfoPanel(pole: Pole, onReportClick: () -> Unit) {
    val statusColor = poleStatusColor(pole.status)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pole.id,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = statusColor.copy(alpha = 0.15f)
                ) {
                    Text(
                        text = "${pole.status.emoji}  ${pole.status.displayName}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = statusColor
                    )
                }
            }
            Text(
                text = "📍 ${pole.streetName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
            Button(
                onClick = onReportClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = StatusWorking)
            ) {
                Text(
                    "📋  Report This Pole",
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF0A1A10)
                )
            }
        }
    }
}

fun poleStatusColor(status: PoleStatus): Color = when (status) {
    PoleStatus.WORKING     -> StatusWorking
    PoleStatus.FUSED       -> StatusFused
    PoleStatus.BURNING_DAY -> StatusBurning
}
