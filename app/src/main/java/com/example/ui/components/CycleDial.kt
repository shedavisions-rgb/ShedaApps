package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CyclePhase
import com.example.ui.theme.FertileTeal
import com.example.ui.theme.PhaseFollicular
import com.example.ui.theme.PhaseLuteal
import com.example.ui.theme.PhaseMenstrual
import com.example.ui.theme.PhaseOvulation
import com.example.ui.theme.PlumDark
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.util.CycleStatus

@Composable
fun CycleDial(
    cycleStatus: CycleStatus,
    onLogPeriodStart: () -> Unit,
    onLogPeriodEnd: () -> Unit,
    onOpenLoggingSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = cycleStatus.progressFraction,
        animationSpec = tween(durationMillis = 1000),
        label = "cycle_progress"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cycle_dial_card"),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Dial Canvas
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(230.dp)
            ) {
                Canvas(modifier = Modifier.size(210.dp)) {
                    val strokeWidth = 16.dp.toPx()
                    val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                    val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

                    // Track Background Arc
                    drawArc(
                        color = Color(0xFFF0E6EA),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )

                    // Phase Segments Representation
                    val totalDays = cycleStatus.totalCycleLength.toFloat()
                    val periodDays = cycleStatus.periodLength.toFloat()
                    val ovulationDay = (cycleStatus.totalCycleLength - 14).toFloat().coerceAtLeast(1f)

                    // Menstrual segment
                    val menstrualSweep = (periodDays / totalDays) * 360f
                    drawArc(
                        color = PhaseMenstrual.copy(alpha = 0.35f),
                        startAngle = -90f,
                        sweepAngle = menstrualSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )

                    // Fertile window segment
                    val fertileStartAngle = -90f + (((ovulationDay - 5) / totalDays) * 360f)
                    val fertileSweep = (6f / totalDays) * 360f
                    drawArc(
                        color = FertileTeal.copy(alpha = 0.35f),
                        startAngle = fertileStartAngle,
                        sweepAngle = fertileSweep,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )

                    // Active Progress Arc
                    val activeSweep = animatedProgress * 360f
                    val phaseColor = when (cycleStatus.phase) {
                        CyclePhase.MENSTRUAL -> PhaseMenstrual
                        CyclePhase.FOLLICULAR -> PhaseFollicular
                        CyclePhase.OVULATORY -> PhaseOvulation
                        CyclePhase.LUTEAL -> PhaseLuteal
                    }

                    drawArc(
                        brush = Brush.sweepGradient(
                            listOf(
                                phaseColor.copy(alpha = 0.7f),
                                phaseColor,
                                phaseColor
                            )
                        ),
                        startAngle = -90f,
                        sweepAngle = activeSweep.coerceAtLeast(2f),
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth + 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                // Dial Inner Center Information
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    // Phase Badge
                    Surface(
                        color = cycleStatus.phase.bgColor,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = cycleStatus.phase.title,
                            color = cycleStatus.phase.primaryColor,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    // Main Cycle Day or Period Status
                    if (cycleStatus.isPeriodToday) {
                        Text(
                            text = "Period",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PhaseMenstrual
                            )
                        )
                        Text(
                            text = "Day ${cycleStatus.currentCycleDay}",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextDark,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    } else if (cycleStatus.isPeriodLate) {
                        Text(
                            text = "Late",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = PhaseMenstrual
                            )
                        )
                        Text(
                            text = "+${cycleStatus.currentCycleDay - cycleStatus.totalCycleLength} days",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    } else {
                        Text(
                            text = "Day ${cycleStatus.currentCycleDay}",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        )
                        Text(
                            text = if (cycleStatus.daysUntilNextPeriod == 1) "Period in 1 day" else "Period in ${cycleStatus.daysUntilNextPeriod} days",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Conception chance pill
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (cycleStatus.conceptionChance == "Peak" || cycleStatus.conceptionChance == "High")
                                    FertileTeal.copy(alpha = 0.15f)
                                else
                                    Color.Black.copy(alpha = 0.05f)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Chance of conception: ",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        )
                        Text(
                            text = cycleStatus.conceptionChance,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (cycleStatus.conceptionChance == "Peak" || cycleStatus.conceptionChance == "High")
                                    FertileTeal
                                else
                                    TextDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (cycleStatus.isPeriodToday) {
                    Button(
                        onClick = onLogPeriodEnd,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("end_period_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "End Period",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                } else {
                    Button(
                        onClick = onLogPeriodStart,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("start_period_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RosePrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Log Period",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                OutlinedButton(
                    onClick = onOpenLoggingSheet,
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("log_symptoms_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Log Symptoms",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }
        }
    }
}
