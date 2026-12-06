package com.pixel.callreminderprototype.core.designsystem.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BrushRowInk = Color(0xFF23211E)
private val BrushRowPaper = Color(0xFFF3D8B0)

/**
 * Native Compose counterpart for the legacy BrushStrokeRow.
 * The brush texture is drawn locally so this component has no WebView asset dependency.
 */
@Composable
fun NativeBrushStrokeRow(
    index: Int,
    title: String,
    subtitle: String? = null,
    showSerialNumber: Boolean = true,
    topRightLabel: String? = null,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = (if (onClick != null) modifier.clickable(onClick = onClick) else modifier).fillMaxWidth().heightIn(min = 76.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showSerialNumber) {
            Surface(
                modifier = Modifier.size(30.dp),
                shape = CircleShape,
                color = if (index in 0..7) Color(0xFFEBD2AE) else Color.Transparent,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, BrushRowInk)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = (index + 1).toString(),
                        color = BrushRowInk,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
        }

        Box(
            modifier = Modifier.weight(1f).heightIn(min = 68.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Canvas(Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val stroke = Path().apply {
                    moveTo(0f, h * 0.20f)
                    cubicTo(w * 0.12f, h * 0.02f, w * 0.20f, h * 0.32f, w * 0.34f, h * 0.17f)
                    cubicTo(w * 0.52f, h * 0.02f, w * 0.62f, h * 0.28f, w * 0.78f, h * 0.14f)
                    cubicTo(w * 0.90f, h * 0.04f, w * 0.96f, h * 0.18f, w, h * 0.12f)
                    lineTo(w, h * 0.86f)
                    cubicTo(w * 0.82f, h * 0.98f, w * 0.68f, h * 0.78f, w * 0.52f, h * 0.91f)
                    cubicTo(w * 0.32f, h * 1.02f, w * 0.18f, h * 0.78f, 0f, h * 0.90f)
                    close()
                }
                drawPath(stroke, BrushRowPaper)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    color = BrushRowInk,
                    fontSize = 18.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = BrushRowInk.copy(alpha = 0.85f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                }
            }
            if (!topRightLabel.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 8.dp),
                    color = Color(0xFFF7E7C9),
                    shape = CircleShape
                ) {
                    Text(
                        text = topRightLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = Color(0xFF6A4A2A),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        trailingContent?.invoke()
    }
}
