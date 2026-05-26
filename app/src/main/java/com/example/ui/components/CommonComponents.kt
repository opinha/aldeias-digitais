package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun IndigenousZigZagPattern(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
    ) {
        val width = size.width
        val height = size.height
        val step = 14.dp.toPx() // Width of one zig-zag peak

        // Draw solid dark brown background
        drawRect(color = DarkBrown)

        val pathOrange = Path()
        val pathWhite = Path()

        var x = -step
        var isUp = true

        pathOrange.moveTo(x, height / 2)
        pathWhite.moveTo(x, height / 2 + 3.dp.toPx())

        while (x < width + step * 2) {
            val nextX = x + step
            val nextY = if (isUp) 2.dp.toPx() else height - 2.dp.toPx()
            
            pathOrange.lineTo(nextX, nextY)
            pathWhite.lineTo(nextX, (nextY + 3.dp.toPx()).coerceAtMost(height))

            x = nextX
            isUp = !isUp
        }

        // Draw bold Orange vibrant zig zag line
        drawPath(
            path = pathOrange,
            color = OrangeVibrant,
            style = Stroke(width = 3.dp.toPx())
        )

        // Draw fine white offset line for geometric contrast
        drawPath(
            path = pathWhite,
            color = OffWhite,
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
fun MemberAvatar(avatarId: String?, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(LightCream),
        contentAlignment = Alignment.Center
    ) {
        when (avatarId) {
            "avatar_1" -> {
                // Drawing 1: Solar / Geometrical Sun
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 3
                    val center = Offset(size.width / 2, size.height / 2)
                    
                    // Background solid circle
                    drawCircle(color = DarkBrown, radius = radius * 1.4f)
                    
                    // Rays
                    val numRays = 8
                    for (i in 0 until numRays) {
                        val angle = (i * (360f / numRays)) * (Math.PI / 180f)
                        val start = Offset(
                            (center.x + Math.cos(angle) * (radius)).toFloat(),
                            (center.y + Math.sin(angle) * (radius)).toFloat()
                        )
                        val end = Offset(
                            (center.x + Math.cos(angle) * (radius * 1.35f)).toFloat(),
                            (center.y + Math.sin(angle) * (radius * 1.35f)).toFloat()
                        )
                        drawLine(
                            color = OrangeVibrant,
                            start = start,
                            end = end,
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                    
                    // Center core
                    drawCircle(color = OrangeVibrant, radius = radius * 0.8f)
                    drawCircle(color = OffWhite, radius = radius * 0.4f)
                }
            }
            "avatar_2" -> {
                // Drawing 2: Tribal Chevron Field (Diamond pattern)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    
                    drawRect(color = OrangeVibrant)
                    
                    // Draw diamond grid line intersections
                    val path = Path()
                    path.moveTo(w / 2, 4.dp.toPx())
                    path.lineTo(w - 4.dp.toPx(), h / 2)
                    path.lineTo(w / 2, h - 4.dp.toPx())
                    path.lineTo(4.dp.toPx(), h / 2)
                    path.close()
                    
                    drawPath(path = path, color = DarkBrown, style = Fill)
                    
                    // Inner diamond
                    val innerPath = Path()
                    innerPath.moveTo(w / 2, h / 2 - 6.dp.toPx())
                    innerPath.lineTo(w / 2 + 6.dp.toPx(), h / 2)
                    innerPath.lineTo(w / 2, h / 2 + 6.dp.toPx())
                    innerPath.lineTo(w / 2 - 6.dp.toPx(), h / 2)
                    innerPath.close()
                    
                    drawPath(path = innerPath, color = OffWhite, style = Fill)
                }
            }
            "avatar_3" -> {
                // Drawing 3: Tribal Arrows / Vertical feathers
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2, size.height / 2)
                    val r = size.minDimension / 2
                    
                    drawCircle(color = DarkBrown, radius = r)
                    
                    // Horizontal bar
                    drawLine(color = OrangeVibrant, start = Offset(4.dp.toPx(), center.y), end = Offset(size.width - 4.dp.toPx(), center.y), strokeWidth = 3.dp.toPx())
                    
                    // 3 Chevrons pointing right
                    val spacing = 8.dp.toPx()
                    for (i in -1..1) {
                        val offset = i * spacing
                        val arrowPath = Path()
                        arrowPath.moveTo(center.x + offset - 6.dp.toPx(), center.y - 10.dp.toPx())
                        arrowPath.lineTo(center.x + offset, center.y)
                        arrowPath.lineTo(center.x + offset - 6.dp.toPx(), center.y + 10.dp.toPx())
                        
                        drawPath(path = arrowPath, color = OffWhite, style = Stroke(width = 2.dp.toPx()))
                    }
                }
            }
            "avatar_4" -> {
                // Drawing 4: Spiral of Life / Sacred geometry
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val r = size.minDimension / 2
                    drawCircle(color = OrangeVibrant, radius = r)
                    
                    // Circular nested bands
                    drawCircle(color = DarkBrown, radius = r * 0.75f, style = Stroke(width = 4.dp.toPx()))
                    drawCircle(color = OffWhite, radius = r * 0.45f, style = Stroke(width = 3.dp.toPx()))
                    drawCircle(color = DarkBrown, radius = r * 0.2f, style = Fill)
                }
            }
            else -> {
                // Fallback standard person icon
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MutedGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Avatar de membro",
                        tint = OffWhite,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QrCodeWidget(data: String, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sizePx = size.minDimension
        val numBlocks = 17
        val blockSize = sizePx / numBlocks

        // Background white plate
        drawRect(Color.White)

        // Seed generator with the text's unique hash code to draw a persistent unique structure
        val hash = data.hashCode()
        val random = java.util.Random(hash.toLong())

        // Function to draw QR anchor/position finders (7x7 black, 5x5 white inside, 3x3 black center)
        fun drawFinderPattern(row: Int, col: Int) {
            val left = col * blockSize
            val top = row * blockSize

            // Outer black
            drawRect(
                color = Color.Black,
                topLeft = Offset(left, top),
                size = Size(blockSize * 7, blockSize * 7)
            )
            // Middle white
            drawRect(
                color = Color.White,
                topLeft = Offset(left + blockSize, top + blockSize),
                size = Size(blockSize * 5, blockSize * 5)
            )
            // Center black
            drawRect(
                color = Color.Black,
                topLeft = Offset(left + blockSize * 2, top + blockSize * 2),
                size = Size(blockSize * 3, blockSize * 3)
            )
        }

        // 3 Standard QR position anchors
        drawFinderPattern(0, 0)
        drawFinderPattern(0, numBlocks - 7)
        drawFinderPattern(numBlocks - 7, 0)

        // Random matrix bits for the data representation
        for (r in 0 until numBlocks) {
            for (c in 0 until numBlocks) {
                // Avoid overlaying position anchors (top-left, top-right, bottom-left)
                val inTopLeft = r < 8 && c < 8
                val inTopRight = r < 8 && c >= numBlocks - 8
                val inBottomLeft = r >= numBlocks - 8 && c < 8

                if (!inTopLeft && !inTopRight && !inBottomLeft) {
                    if (random.nextBoolean()) {
                        drawRect(
                            color = Color.Black,
                            topLeft = Offset(c * blockSize, r * blockSize),
                            size = Size(blockSize + 0.5f, blockSize + 0.5f) // overlay tiny overlap to prevent grid lines
                        )
                    }
                }
            }
        }
    }
}
