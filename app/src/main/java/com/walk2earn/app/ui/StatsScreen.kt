package com.walk2earn.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.common.shape.Shape
import com.walk2earn.app.api.ApiClient
import com.walk2earn.app.api.StepSummaryResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val darkBackground = Color(0xFF0F1015)
private val cardBackground = Color(0xFF1B1D26)
private val accentGold = Color(0xFFE5C158)
private val accentNeon = Color(0xFF00E6A1)
private val textMuted = Color(0xFF94A0B2)

enum class TimeRange { WEEK, MONTH, YEAR }

@Composable
fun StatsScreen(
    userId: String,
    onBack: () -> Unit
) {
    var selectedRange by remember { mutableStateOf(TimeRange.WEEK) }
    var summaryData by remember { mutableStateOf<StepSummaryResponse?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    val modelProducer = remember { CartesianChartModelProducer() }
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    LaunchedEffect(selectedRange) {
        isLoading = true
        errorMessage = null
        
        val calendar = Calendar.getInstance()
        val endDateStr = dateFormat.format(calendar.time)
        
        when (selectedRange) {
            TimeRange.WEEK -> calendar.add(Calendar.DAY_OF_YEAR, -6)
            TimeRange.MONTH -> calendar.add(Calendar.DAY_OF_YEAR, -29)
            TimeRange.YEAR -> calendar.add(Calendar.MONTH, -11)
        }
        val startDateStr = dateFormat.format(calendar.time)

        try {
            val response = withContext(Dispatchers.IO) {
                ApiClient.api.getStepSummary(userId, startDateStr, endDateStr)
            }
            summaryData = response
            
            val stepsList = response.history.map { it.verified_steps.toInt() }
            if (stepsList.isNotEmpty()) {
                modelProducer.runTransaction { 
                    columnSeries { series(stepsList) }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            errorMessage = "Failed to load data. Please try again. ${e.message}"
        } finally {
            isLoading = false
        }
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = darkBackground) {
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 60.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Top
                ) {
                    Spacer(Modifier.height(8.dp))
                    
                    OutlinedButton(
                        onClick = onBack,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("← BACK", letterSpacing = 1.sp, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(16.dp))
                    
                    Text(
                        "ACTIVITY STATS", 
                        fontSize = 32.sp, 
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 2.sp
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "TRACK YOUR FITNESS JOURNEY", 
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accentGold,
                        letterSpacing = 2.sp
                    )

                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TimeRange.values().forEach { range ->
                            val isSelected = selectedRange == range
                            OutlinedButton(
                                onClick = { selectedRange = range },
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.textButtonColors(
                                    containerColor = if (isSelected) cardBackground else Color.Transparent,
                                    contentColor = if (isSelected) accentNeon else textMuted
                                )
                            ) {
                                Text(range.name, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, fontSize = 12.sp)
                            }
                        }
                    }
                    
                    Spacer(Modifier.height(24.dp))

                    if (isLoading) {
                        Column(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = accentNeon)
                        }
                    } else if (errorMessage != null) {
                        Column(
                            modifier = Modifier.fillMaxWidth().height(200.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(errorMessage!!, color = Color.Red)
                        }
                    } else {
                        val total = summaryData?.total_steps ?: 0L
                        
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBackground)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("TOTAL STEPS (${selectedRange.name})", color = textMuted, fontSize = 12.sp, letterSpacing = 1.sp)
                                Spacer(Modifier.height(8.dp))
                                Text("%,d".format(total), fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }

                        val totalDistance = total * 0.0008f
                        val totalCalories = total * 0.04f
                        Spacer(Modifier.height(16.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBackground)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(20.dp),
                                horizontalArrangement = Arrangement.SpaceAround,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("TOTAL DISTANCE", color = textMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(String.format(Locale.US, "%.2f km", totalDistance), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                                Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.1f)))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("TOTAL CALORIES", color = textMuted, fontSize = 10.sp, letterSpacing = 1.5.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text(String.format(Locale.US, "%.0f kcal", totalCalories), color = accentGold, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        
                        Spacer(Modifier.height(32.dp))
                        
                        if (summaryData?.history?.isEmpty() == true) {
                            Text("No step data found for this period.", color = textMuted, modifier = Modifier.align(Alignment.CenterHorizontally))
                        } else {
                            CartesianChartHost(
                                chart = rememberCartesianChart(
                                    rememberColumnCartesianLayer(
                                        ColumnCartesianLayer.ColumnProvider.series(
                                            rememberLineComponent(
                                                color = accentNeon,
                                                thickness = 12.dp,
                                                shape = Shape.Rectangle
                                            )
                                        )
                                    ),
                                    startAxis = rememberStartAxis(
                                        label = rememberTextComponent(color = textMuted)
                                    ),
                                    bottomAxis = rememberBottomAxis(
                                        label = null
                                    )
                                ),
                                modelProducer = modelProducer,
                                modifier = Modifier.fillMaxWidth().height(220.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(darkBackground)
                ) {
                    BannerAd()
                }
            }
        }
    }
}
