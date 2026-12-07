package com.pixel.callreminderprototype.features.automation.presentation.hydration

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.pixel.callreminderprototype.core.designsystem.components.WheelTickPlayer
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

private val HydrationWheelPaper = Color(0xFFFADFB6)
private val HydrationWheelInk = Color(0xFF19191D)
private val HydrationWheelCard = Color(0xFFF3E9D9)

/**
 * Native Compose port of React WaterQuantityField.
 * Selection is committed only when the user presses Set Quantity.
 */
@Composable
internal fun HydrationQuantityField(
    value: String,
    onChange: (String) -> Unit
) {
    var dialogOpen by remember { mutableIntStateOf(0) }
    var selectedIndex by remember(value) {
        mutableIntStateOf(HydrationQuantityOptions.indexOf(value))
    }

    OutlinedButton(
        onClick = {
            selectedIndex = HydrationQuantityOptions.indexOf(value)
            dialogOpen = 1
        },
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(value.ifBlank { "Tap to set quantity (100 mL – 10 L)" })
    }

    if (dialogOpen == 1) {
        HydrationQuantityWheelDialog(
            initialIndex = selectedIndex,
            onDismiss = { dialogOpen = 0 },
            onConfirm = { index ->
                selectedIndex = index
                onChange(HydrationQuantityOptions.valueAt(index))
                dialogOpen = 0
            }
        )
    }
}

@Composable
private fun HydrationQuantityWheelDialog(
    initialIndex: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex.coerceIn(0, HydrationQuantityOptions.values.lastIndex))
    val flingBehavior = rememberSnapFlingBehavior(
        lazyListState = listState,
        snapPosition = SnapPosition.Center
    )
    val scope = rememberCoroutineScope()
    var selectedIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, HydrationQuantityOptions.values.lastIndex)) }
    var lastTickIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, HydrationQuantityOptions.values.lastIndex)) }

    LaunchedEffect(Unit) {
        listState.scrollToItem(selectedIndex)
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            val layout = listState.layoutInfo
            val center = (layout.viewportStartOffset + layout.viewportEndOffset) / 2
            layout.visibleItemsInfo.minByOrNull { item ->
                kotlin.math.abs((item.offset + item.size / 2) - center)
            }?.index
        }.distinctUntilChanged().collect { centeredIndex ->
            centeredIndex?.let { index ->
                if (index != lastTickIndex) {
                    WheelTickPlayer.play(if (index < lastTickIndex) "up" else "down")
                    lastTickIndex = index
                }
                selectedIndex = index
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
            nearest?.let {
                if (it.index != selectedIndex) WheelTickPlayer.play(if (it.index < selectedIndex) "up" else "down")
                selectedIndex = it.index
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(HydrationWheelPaper, RoundedCornerShape(22.dp))
                .border(1.5.dp, HydrationWheelInk, RoundedCornerShape(22.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Water Quantity",
                modifier = Modifier.fillMaxWidth(),
                color = HydrationWheelInk,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                text = "Scroll to choose between 100 mL and 10 L",
                modifier = Modifier.fillMaxWidth(),
                color = HydrationWheelInk.copy(alpha = 0.7f),
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(192.dp)
                    .background(HydrationWheelCard.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .border(1.5.dp, HydrationWheelInk, RoundedCornerShape(16.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(HydrationWheelInk.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                        .border(1.dp, HydrationWheelInk.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                )
                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(vertical = 66.dp),
                    flingBehavior = flingBehavior,
                    modifier = Modifier.fillMaxWidth().height(176.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    itemsIndexed(HydrationQuantityOptions.values) { index, quantity ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                 .clickable {
                                    selectedIndex = index
                                    scope.launch { listState.animateScrollToItem(index) }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = quantity,
                                color = if (index == selectedIndex) HydrationWheelInk else HydrationWheelInk.copy(alpha = 0.45f),
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = if (index == selectedIndex) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                ) { Text("Cancel") }
                Button(
                    onClick = { onConfirm(selectedIndex) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = HydrationWheelInk,
                        contentColor = HydrationWheelPaper
                    )
                ) { Text("Set Quantity") }
            }
        }
    }
}
