package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Dialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DateFormat
import java.util.Calendar
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged

private val TimeWheelPaper = Color(0xFFFADFB6)
private val TimeWheelInk = Color(0xFF19191D)
private val TimeWheelCard = Color(0xFFF3E9D9)
private val TimeWheelHours = (1..12).map { it.toString() }
private val TimeWheelMinutes = (0..59).map { it.toString().padStart(2, '0') }
private val TimeWheelPeriods = listOf("AM", "PM")

private fun formatNativeWheelTime(hour24: Int, minute: Int): String {
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour24)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return DateFormat.getTimeInstance(DateFormat.SHORT).format(calendar.time)
}

internal data class TimeWheelParts(
    val hourIndex: Int,
    val minuteIndex: Int,
    val periodIndex: Int
)

internal object NativeTimeSelectionPolicy {
    fun isSelectable(
        hour24: Int,
        minute: Int,
        selectedDateMillis: Long?,
        allowPastTime: Boolean,
        nowMillis: Long = System.currentTimeMillis()
    ): Boolean {
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val currentMinute = (now.clone() as Calendar).apply {
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val candidate = Calendar.getInstance().apply {
            timeInMillis = selectedDateMillis ?: nowMillis
            set(Calendar.HOUR_OF_DAY, hour24)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (selectedDateMillis != null) {
            val selectedDayStart = (candidate.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
            }.timeInMillis
            val todayStart = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
            if (selectedDayStart > todayStart) return true
        }
        if (allowPastTime && candidate.timeInMillis < currentMinute.timeInMillis) return true
        return candidate.timeInMillis >= currentMinute.timeInMillis + 60_000L
    }
}

private fun isWheelTimeSelectable(
    hour24: Int,
    minute: Int,
    selectedDateMillis: Long?,
    allowPastTime: Boolean
): Boolean = NativeTimeSelectionPolicy.isSelectable(
    hour24 = hour24,
    minute = minute,
    selectedDateMillis = selectedDateMillis,
    allowPastTime = allowPastTime
)

private fun hourFromWheel(hourIndex: Int, periodIndex: Int): Int {
    val hour12 = TimeWheelHours.getOrNull(hourIndex)?.toIntOrNull() ?: 8
    return (hour12 % 12) + if (periodIndex == 1) 12 else 0
}

internal object NativeTimeWheel {
    fun toParts(hour24: Int, minute: Int): TimeWheelParts {
        val safeHour = ((hour24 % 24) + 24) % 24
        val hour12 = if (safeHour % 12 == 0) 12 else safeHour % 12
        return TimeWheelParts(
            hourIndex = hour12 - 1,
            minuteIndex = minute.coerceIn(0, 59),
            periodIndex = if (safeHour >= 12) 1 else 0
        )
    }

    fun fromParts(hourIndex: Int, minuteIndex: Int, periodIndex: Int): Pair<Int, Int> {
        val hour12 = TimeWheelHours.getOrNull(hourIndex)?.toIntOrNull() ?: 8
        val minute = minuteIndex.coerceIn(0, 59)
        val hour24 = (hour12 % 12) + if (periodIndex == 1) 12 else 0
        return hour24 to minute
    }
}

/** Native three-column 12-hour wheel port of the React TimePickerField. */
@Composable
internal fun NativeTimeWheelField(
    hour24: Int,
    minute: Int,
    isEmpty: Boolean,
    modifier: Modifier = Modifier,
    selectedDateMillis: Long? = null,
    allowPastTime: Boolean = true,
    onChange: (Int, Int) -> Unit
) {
    var dialogOpen by remember { mutableStateOf(false) }
    var selectedHour by remember(hour24, minute) { mutableIntStateOf(NativeTimeWheel.toParts(hour24, minute).hourIndex) }
    var selectedMinute by remember(hour24, minute) { mutableIntStateOf(NativeTimeWheel.toParts(hour24, minute).minuteIndex) }
    var selectedPeriod by remember(hour24, minute) { mutableIntStateOf(NativeTimeWheel.toParts(hour24, minute).periodIndex) }

    OutlinedButton(
        onClick = {
            val parts = NativeTimeWheel.toParts(hour24, minute)
            selectedHour = parts.hourIndex
            selectedMinute = parts.minuteIndex
            selectedPeriod = parts.periodIndex
            dialogOpen = true
        },
        modifier = modifier.fillMaxWidth()
    ) {
        Text(if (isEmpty) "Select time" else formatNativeWheelTime(hour24, minute))
    }

    if (dialogOpen) {
        Dialog(onDismissRequest = { dialogOpen = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TimeWheelPaper, RoundedCornerShape(22.dp))
                    .border(1.5.dp, TimeWheelInk, RoundedCornerShape(22.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Choose time",
                    modifier = Modifier.fillMaxWidth(),
                    color = TimeWheelInk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(192.dp)
                        .background(TimeWheelCard.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .border(1.5.dp, TimeWheelInk, RoundedCornerShape(16.dp))
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.Center).fillMaxWidth().height(44.dp)
                            .background(TimeWheelInk.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                            .border(1.dp, TimeWheelInk.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                    ) {}
                    Row(
                        modifier = Modifier.fillMaxWidth().height(176.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TimeWheelColumn(
                            values = TimeWheelHours,
                            selectedIndex = selectedHour,
                            modifier = Modifier.weight(1f),
                            isItemEnabled = { index -> isWheelTimeSelectable(hourFromWheel(index, selectedPeriod), selectedMinute, selectedDateMillis, allowPastTime) },
                            onSelect = { selectedHour = it }
                        )
                        TimeWheelColumn(
                            values = TimeWheelMinutes,
                            selectedIndex = selectedMinute,
                            modifier = Modifier.weight(1f),
                            isItemEnabled = { index -> isWheelTimeSelectable(hourFromWheel(selectedHour, selectedPeriod), index, selectedDateMillis, allowPastTime) },
                            onSelect = { selectedMinute = it }
                        )
                        TimeWheelColumn(
                            values = TimeWheelPeriods,
                            selectedIndex = selectedPeriod,
                            modifier = Modifier.weight(1f),
                            isItemEnabled = { index -> isWheelTimeSelectable(hourFromWheel(selectedHour, index), selectedMinute, selectedDateMillis, allowPastTime) },
                            onSelect = { selectedPeriod = it }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { dialogOpen = false },
                        modifier = Modifier.weight(1f)
                    ) { Text("Cancel") }
                    Button(
                        onClick = {
                            val (hour, minuteValue) = NativeTimeWheel.fromParts(selectedHour, selectedMinute, selectedPeriod)
                            onChange(hour, minuteValue)
                            dialogOpen = false
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TimeWheelInk,
                            contentColor = TimeWheelPaper
                        )
                    ) { Text("Set Time") }
                }
            }
        }
    }
}

private fun nearestEnabledWheelIndex(
    startIndex: Int,
    itemCount: Int,
    isItemEnabled: (Int) -> Boolean
): Int? {
    if (itemCount <= 0) return null
    val start = startIndex.coerceIn(0, itemCount - 1)
    if (isItemEnabled(start)) return start
    for (distance in 1 until itemCount) {
        val after = start + distance
        val before = start - distance
        if (after < itemCount && isItemEnabled(after)) return after
        if (before >= 0 && isItemEnabled(before)) return before
    }
    return null
}

@Composable
private fun TimeWheelColumn(
    values: List<String>,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    isItemEnabled: (Int) -> Boolean = { true },
    onSelect: (Int) -> Unit
) {
    val safeIndex = selectedIndex.coerceIn(0, values.lastIndex)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeIndex)
    var lastTickIndex by remember { mutableIntStateOf(safeIndex) }
    val flingBehavior = rememberSnapFlingBehavior(
        lazyListState = listState,
        snapPosition = SnapPosition.Center
    )

    LaunchedEffect(safeIndex, isItemEnabled) {
        val target = nearestEnabledWheelIndex(safeIndex, values.size, isItemEnabled)
        if (target != null) {
            if (target != safeIndex) onSelect(target)
            listState.scrollToItem(target)
        } else {
            listState.scrollToItem(safeIndex)
        }
    }
    LaunchedEffect(listState, isItemEnabled) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            layout.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size / 2) - center)
            }?.index
        }.distinctUntilChanged().collect { centeredIndex ->
            centeredIndex?.let { index ->
                val target = nearestEnabledWheelIndex(index, values.size, isItemEnabled)
                if (target != null && target != lastTickIndex) {
                    WheelTickPlayer.play(if (target < lastTickIndex) "up" else "down")
                    lastTickIndex = target
                }
            }
        }
    }
    LaunchedEffect(listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            val layout = listState.layoutInfo
            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            val nearest = layout.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size / 2) - center)
            }
            nearest?.let { item ->
                nearestEnabledWheelIndex(item.index, values.size, isItemEnabled)?.let { target ->
                    onSelect(target)
                }
            }
        }
    }

    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(vertical = 66.dp),
        flingBehavior = flingBehavior,
        modifier = modifier.height(176.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        itemsIndexed(values) { index, value ->
            Box(
                modifier = Modifier.fillMaxWidth().height(44.dp).clickable(enabled = isItemEnabled(index)) {
                    onSelect(index)
                },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = value,
                    color = when {
                        !isItemEnabled(index) -> TimeWheelInk.copy(alpha = 0.18f)
                        index == safeIndex -> TimeWheelInk
                        else -> TimeWheelInk.copy(alpha = 0.45f)
                    },
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = if (index == safeIndex) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}
