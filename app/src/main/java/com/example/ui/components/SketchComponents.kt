package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Task

// Stylistic Palette
val PaperColor = Color(0xFFFAF4EC)        // Cream, sketchbook paper
val DeepCharcoal = Color(0xFF26211E)      // Charcoal pencil outline
val DuskyPink = Color(0xFFA78274)         // Pinkish accent/labels
val LightCharcoal = Color(0xFF827670)     // Muted text/dates
val TimerBgColor = Color(0xFFD2C1B5)      // Timer light circle partition
val AccentGreen = Color(0xFF5A7D5E)       // Checklist green checkmark

/**
 * Draws a hand-drawn straight or curved pencil stroke.
 */
fun DrawScope.drawSketchedStroke(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 3f,
    skew: Float = 2f
) {
    val path = Path()
    path.moveTo(start.x, start.y)
    
    val midX = (start.x + end.x) / 2
    val midY = (start.y + end.y) / 2
    
    // Stable pseudo-random offsets based on start/end to avoid recomposition flickering
    val factor = (start.x + start.y).hashCode() % 100 / 100f
    val jitterX = skew * (factor - 0.5f)
    val jitterY = skew * (1.0f - factor)

    path.quadraticTo(
        midX + jitterX,
        midY + jitterY,
        end.x,
        end.y
    )
    
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth)
    )
}

/**
 * Draws a sketched oval loop (used for headers and enclosing shapes).
 * Standardizes double overlapping loops to create the hand-drawn scribbled effect.
 */
fun DrawScope.drawSketchedOval(
    rect: Rect,
    color: Color,
    strokeWidth: Float = 3.5f
) {
    val cx = rect.left + rect.width / 2
    val cy = rect.top + rect.height / 2
    val rx = rect.width / 2
    val ry = rect.height / 2

    // Loop 1
    val path1 = Path()
    for (i in 0..360 step 10) {
        val angleRad = Math.toRadians(i.toDouble())
        val variation = 1.0f + 0.02f * Math.sin(angleRad * 3).toFloat()
        val x = cx + rx * Math.cos(angleRad).toFloat() * variation
        val y = cy + ry * Math.sin(angleRad).toFloat() * variation
        if (i == 0) path1.moveTo(x, y) else path1.lineTo(x, y)
    }
    path1.close()
    drawPath(path = path1, color = color, style = Stroke(width = strokeWidth))

    // Loop 2 (slightly offset, overlapping)
    val path2 = Path()
    val dx = rx * 0.03f
    val dy = ry * 0.02f
    for (i in 5..365 step 12) {
        val angleRad = Math.toRadians(i.toDouble())
        val variation = 0.98f + 0.03f * Math.cos(angleRad * 2).toFloat()
        val x = cx + dx + rx * Math.cos(angleRad).toFloat() * variation
        val y = cy + dy + ry * Math.sin(angleRad).toFloat() * variation
        if (i == 5) path2.moveTo(x, y) else path2.lineTo(x, y)
    }
    drawPath(path = path2, color = color, style = Stroke(width = strokeWidth - 0.5f))
}

/**
 * A beautiful header styled with the hand-drawn double-oval boundary.
 */
@Composable
fun SketchOvalHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(60.dp)
        ) {
            drawSketchedOval(
                rect = Rect(0f, 0f, size.width, size.height),
                color = DeepCharcoal,
                strokeWidth = 3.5f
            )
        }
        Text(
            text = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Normal,
            color = DeepCharcoal,
            fontFamily = FontFamily.Serif,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Hand-drawn horizontal divider line with organic wiggles.
 */
@Composable
fun SketchDivider(
    modifier: Modifier = Modifier,
    color: Color = DeepCharcoal,
    strokeWidth: Float = 3f
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.4.dp)
            .padding(vertical = 1.dp)
    ) {
        drawSketchedStroke(
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            color = color,
            strokeWidth = strokeWidth,
            skew = 4f
        )
    }
}

/**
 * Sketched custom checkbox with hand-drawn box and checkmark.
 */
@Composable
fun SketchCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(36.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 6f
            val w = size.width
            val h = size.height
            
            // Draw a double-loop sketchy square box
            val rect = Rect(pad, pad, w - pad, h - pad)
            drawSketchedStroke(Offset(rect.left, rect.top), Offset(rect.right, rect.top + 1f), DeepCharcoal, 3f)
            drawSketchedStroke(Offset(rect.right, rect.top), Offset(rect.right - 1f, rect.bottom), DeepCharcoal, 3f)
            drawSketchedStroke(Offset(rect.right, rect.bottom), Offset(rect.left, rect.bottom - 1f), DeepCharcoal, 3f)
            drawSketchedStroke(Offset(rect.left, rect.bottom), Offset(rect.left + 1f, rect.top), DeepCharcoal, 3f)

            // Overlap line for a loose look
            drawSketchedStroke(Offset(rect.left - 2f, rect.top - 1f), Offset(rect.right + 2f, rect.top - 2f), DeepCharcoal, 2f)

            if (checked) {
                val path = Path()
                path.moveTo(w * 0.25f, h * 0.45f)
                path.quadraticTo(w * 0.4f, h * 0.75f, w * 0.45f, h * 0.8f)
                path.quadraticTo(w * 0.65f, h * 0.4f, w * 0.85f, h * 0.2f)
                
                drawPath(
                    path = path,
                    color = AccentGreen,
                    style = Stroke(width = 5f)
                )
            }
        }
    }
}

/**
 * Task card designed to look exactly like Screen 2 / Screen 4 lists.
 */
@Composable
fun SketchTaskCard(
    task: Task,
    onClick: () -> Unit,
    onChecked: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            SketchCheckbox(
                checked = task.completed,
                onCheckedChange = { onChecked() }
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = task.title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Serif,
                    color = if (task.completed) LightCharcoal else DeepCharcoal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                )
                
                Spacer(modifier = Modifier.height(3.dp))
                
                if (task.time.isNotEmpty()) {
                    Text(
                        text = task.time,
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        color = DuskyPink,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            if (task.timerMinutes > 0) {
                val durationText = when {
                    task.timerMinutes >= 60 -> {
                        val hrs = task.timerMinutes / 60
                        val mins = task.timerMinutes % 60
                        if (mins > 0) "${hrs}ч ${mins}мин" else "${hrs}ч"
                    }
                    else -> "${task.timerMinutes} мин"
                }
                Text(
                    text = durationText,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Serif,
                    color = DeepCharcoal,
                    modifier = Modifier.padding(end = 12.dp)
                )
            }

            // Trash can/delete action button
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clickable { onDelete() },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    drawSketchedStroke(Offset(2f, 4f), Offset(w - 2f, 4f), DeepCharcoal, 2.5f)
                    drawSketchedStroke(Offset(w / 2 - 4f, 4f), Offset(w / 2 - 4f, 1f), DeepCharcoal, 2f)
                    drawSketchedStroke(Offset(w / 2 - 4f, 1f), Offset(w / 2 + 4f, 1f), DeepCharcoal, 2f)
                    drawSketchedStroke(Offset(w / 2 + 4f, 1f), Offset(w / 2 + 4f, 4f), DeepCharcoal, 2f)
                    drawSketchedStroke(Offset(4f, 4f), Offset(5f, h - 2f), DeepCharcoal, 2.5f)
                    drawSketchedStroke(Offset(5f, h - 2f), Offset(w - 5f, h - 2f), DeepCharcoal, 2.5f)
                    drawSketchedStroke(Offset(w - 5f, h - 2f), Offset(w - 4f, 4f), DeepCharcoal, 2.5f)
                    drawSketchedStroke(Offset(w * 0.35f, 6f), Offset(w * 0.35f, h - 4f), DeepCharcoal, 1.5f)
                    drawSketchedStroke(Offset(w * 0.65f, 6f), Offset(w * 0.65f, h - 4f), DeepCharcoal, 1.5f)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(10.dp))
        SketchDivider(color = LightCharcoal.copy(alpha = 0.3f), strokeWidth = 1.5f)
    }
}

/**
 * Circle button that encloses a sketched mark with hand-drawn loops.
 */
@Composable
fun SketchCircleActionButton(
    type: String, // "X", "V", "PAUSE", "PLAY"
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    sizeDp: Int = 64
) {
    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null, 
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 6f
            val w = size.width
            val h = size.height

            drawSketchedOval(
                rect = Rect(pad, pad, w - pad, h - pad),
                color = DeepCharcoal,
                strokeWidth = 3f
            )

            val innerW = w - pad * 2
            val innerH = h - pad * 2
            val left = pad
            val top = pad

            when (type.uppercase()) {
                "X" -> {
                    val offset1 = innerW * 0.28f
                    val offset2 = innerW * 0.72f
                    drawSketchedStroke(
                        start = Offset(left + offset1, top + offset1),
                        end = Offset(left + offset2, top + offset2),
                        color = DeepCharcoal,
                        strokeWidth = 3.5f
                    )
                    drawSketchedStroke(
                        start = Offset(left + offset2, top + offset1),
                        end = Offset(left + offset1, top + offset2),
                        color = DeepCharcoal,
                        strokeWidth = 3.5f
                    )
                }
                "V" -> {
                    val path = Path()
                    path.moveTo(left + innerW * 0.28f, top + innerH * 0.5f)
                    path.quadraticTo(
                        left + innerW * 0.44f, top + innerH * 0.76f,
                        left + innerW * 0.48f, top + innerH * 0.8f
                    )
                    path.quadraticTo(
                        left + innerW * 0.64f, top + innerH * 0.44f,
                        left + innerW * 0.76f, top + innerH * 0.26f
                    )
                    drawPath(
                        path = path,
                        color = DeepCharcoal,
                        style = Stroke(width = 4f)
                    )
                }
                "PAUSE" -> {
                    val pHeight = innerH * 0.44f
                    val pY = top + (innerH - pHeight) / 2
                    
                    val x1 = left + innerW * 0.36f
                    val x2 = left + innerW * 0.54f
                    
                    drawSketchedStroke(Offset(x1, pY), Offset(x1, pY + pHeight), DeepCharcoal, 3.5f)
                    drawSketchedStroke(Offset(x1 + 2f, pY), Offset(x1 + 2f, pY + pHeight), DeepCharcoal, 2f)
                    
                    drawSketchedStroke(Offset(x2, pY), Offset(x2, pY + pHeight), DeepCharcoal, 3.5f)
                    drawSketchedStroke(Offset(x2 + 2f, pY), Offset(x2 + 2f, pY + pHeight), DeepCharcoal, 2f)
                }
                "PLAY" -> {
                    val xStart = left + innerW * 0.38f
                    val xEnd = left + innerW * 0.68f
                    val yTop = top + innerH * 0.28f
                    val yMid = top + innerH * 0.5f
                    val yBot = top + innerH * 0.72f

                    drawSketchedStroke(Offset(xStart, yTop), Offset(xStart, yBot), DeepCharcoal, 3.5f)
                    drawSketchedStroke(Offset(xStart, yTop), Offset(xEnd, yMid), DeepCharcoal, 3.5f)
                    drawSketchedStroke(Offset(xStart, yBot), Offset(xEnd, yMid), DeepCharcoal, 3.5f)
                    
                    drawSketchedStroke(Offset(xStart + 6f, yTop + 8f), Offset(xStart + 6f, yBot - 8f), DeepCharcoal, 1.5f)
                }
            }
        }
    }
}

/**
 * Custom bottom navigation tabs that matches Screen 2 and Screen 4 exactly.
 */
@Composable
fun SketchBottomBar(
    selectedTab: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column {
        SketchDivider(color = DeepCharcoal.copy(alpha = 0.5f), strokeWidth = 2.5f)
        
        Row(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clickable { onTabSelected("home") },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val col = if (selectedTab == "home") DeepCharcoal else LightCharcoal
                    val sw = if (selectedTab == "home") 3.5f else 2f

                    val topY = h * 0.25f
                    val wallLeft = w * 0.26f
                    val wallRight = w * 0.74f
                    val wallTop = h * 0.46f
                    val wallBot = h * 0.84f

                    drawSketchedStroke(Offset(w / 2, topY), Offset(wallLeft - 10f, wallTop), col, sw)
                    drawSketchedStroke(Offset(w / 2, topY), Offset(wallRight + 10f, wallTop), col, sw)
                    drawSketchedStroke(Offset(wallLeft, wallTop), Offset(wallLeft, wallBot), col, sw)
                    drawSketchedStroke(Offset(wallRight, wallTop), Offset(wallRight, wallBot), col, sw)
                    drawSketchedStroke(Offset(wallLeft, wallBot), Offset(wallRight, wallBot), col, sw)
                    val doorLeft = w * 0.42f
                    val doorRight = w * 0.58f
                    val doorTop = h * 0.62f
                    drawSketchedStroke(Offset(doorLeft, wallBot), Offset(doorLeft, doorTop), col, sw - 0.5f)
                    drawSketchedStroke(Offset(doorLeft, doorTop), Offset(doorRight, doorTop), col, sw - 0.5f)
                    drawSketchedStroke(Offset(doorRight, doorTop), Offset(doorRight, wallBot), col, sw - 0.5f)
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clickable { onTabSelected("calendar") },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val col = if (selectedTab == "calendar") DeepCharcoal else LightCharcoal
                    val sw = if (selectedTab == "calendar") 3.5f else 2f

                    if (selectedTab == "calendar") {
                        val bLeft = w * 0.24f
                        val bRight = w * 0.76f
                        val bTop = h * 0.28f
                        val bBot = h * 0.88f

                        drawSketchedStroke(Offset(bLeft, bTop), Offset(bRight, bTop), col, sw)
                        drawSketchedStroke(Offset(bRight, bTop), Offset(bRight, bBot), col, sw)
                        drawSketchedStroke(Offset(bRight, bBot), Offset(bLeft, bBot), col, sw)
                        drawSketchedStroke(Offset(bLeft, bBot), Offset(bLeft, bTop), col, sw)

                        val spY1 = bTop - 8f
                        val spY2 = bTop + 2f
                        drawSketchedOval(Rect(w * 0.32f, spY1, w * 0.40f, spY2), col, 2f)
                        drawSketchedOval(Rect(w * 0.48f, spY1, w * 0.56f, spY2), col, 2f)
                        drawSketchedOval(Rect(w * 0.64f, spY1, w * 0.72f, spY2), col, 2f)

                        drawSketchedStroke(Offset(bLeft + 8f, h * 0.45f), Offset(bRight - 8f, h * 0.45f), col, 1.5f)
                        drawSketchedStroke(Offset(bLeft + 8f, h * 0.58f), Offset(bRight - 8f, h * 0.58f), col, 1.5f)
                        drawSketchedStroke(Offset(bLeft + 8f, h * 0.71f), Offset(bRight - 8f, h * 0.71f), col, 1.5f)

                        drawSketchedStroke(Offset(bRight + 2f, h * 0.45f), Offset(bRight + 12f, h * 0.15f), col, 2f)
                        drawSketchedStroke(Offset(bRight + 12f, h * 0.15f), Offset(bRight + 16f, h * 0.18f), col, 2f)
                        drawSketchedStroke(Offset(bRight + 16f, h * 0.18f), Offset(bRight + 6f, h * 0.48f), col, 2f)
                        drawSketchedStroke(Offset(bRight + 6f, h * 0.48f), Offset(bRight + 2f, h * 0.45f), col, 2f)
                    } else {
                        val bLeft = w * 0.24f
                        val bRight = w * 0.76f
                        val bTop = h * 0.28f
                        val bBot = h * 0.88f

                        drawSketchedStroke(Offset(bLeft, bTop), Offset(bRight, bTop), col, sw)
                        drawSketchedStroke(Offset(bRight, bTop), Offset(bRight, bBot), col, sw)
                        drawSketchedStroke(Offset(bRight, bBot), Offset(bLeft, bBot), col, sw)
                        drawSketchedStroke(Offset(bLeft, bBot), Offset(bLeft, bTop), col, sw)

                        val ringX1 = w * 0.38f
                        val ringX2 = w * 0.62f
                        drawSketchedStroke(Offset(ringX1, bTop - 8f), Offset(ringX1, bTop + 4f), col, 2f)
                        drawSketchedStroke(Offset(ringX2, bTop - 8f), Offset(ringX2, bTop + 4f), col, 2f)

                        drawSketchedStroke(Offset(bLeft + 3f, bBot + 4f), Offset(bRight + 3f, bBot + 4f), col, 1.5f)
                        drawSketchedStroke(Offset(bRight + 3f, bTop + 4f), Offset(bRight + 3f, bBot + 4f), col, 1.5f)

                        drawSketchedStroke(Offset(w * 0.4f, h * 0.48f), Offset(w * 0.43f, h * 0.44f), col, 2.5f)
                        drawSketchedStroke(Offset(w * 0.43f, h * 0.44f), Offset(w * 0.43f, h * 0.74f), col, 2.5f)
                        
                        val p3 = Path()
                        p3.moveTo(w * 0.52f, h * 0.44f)
                        p3.lineTo(w * 0.62f, h * 0.44f)
                        p3.lineTo(w * 0.55f, h * 0.56f)
                        p3.quadraticTo(w * 0.65f, h * 0.58f, w * 0.62f, h * 0.72f)
                        p3.quadraticTo(w * 0.52f, h * 0.76f, w * 0.48f, h * 0.68f)
                        drawPath(path = p3, color = col, style = Stroke(width = 2.5f))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clickable { onTabSelected("add") },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val col = if (selectedTab == "add") DeepCharcoal else LightCharcoal
                    val sw = if (selectedTab == "add") 3.5f else 2f

                    val margin = 8f
                    val r = Rect(margin, margin, w - margin, h - margin)
                    
                    drawSketchedStroke(Offset(r.left + 8f, r.top), Offset(r.right - 8f, r.top), col, sw)
                    drawSketchedStroke(Offset(r.right, r.top + 8f), Offset(r.right, r.bottom - 8f), col, sw)
                    drawSketchedStroke(Offset(r.right - 8f, r.bottom), Offset(r.left + 8f, r.bottom), col, sw)
                    drawSketchedStroke(Offset(r.left, r.bottom - 8f), Offset(r.left, r.top + 8f), col, sw)

                    drawSketchedStroke(Offset(r.left + 8f, r.top), Offset(r.left, r.top + 8f), col, sw)
                    drawSketchedStroke(Offset(r.right - 8f, r.top), Offset(r.right, r.top + 8f), col, sw)
                    drawSketchedStroke(Offset(r.right - 8f, r.bottom), Offset(r.right, r.bottom - 8f), col, sw)
                    drawSketchedStroke(Offset(r.left + 8f, r.bottom), Offset(r.left, r.bottom - 8f), col, sw)

                    val pSize = w * 0.22f
                    drawSketchedStroke(Offset(w / 2 - pSize, h / 2), Offset(w / 2 + pSize, h / 2), col, sw + 1f)
                    drawSketchedStroke(Offset(w / 2, h / 2 - pSize), Offset(w / 2, h / 2 + pSize), col, sw + 1f)
                }
            }
        }
    }
}
