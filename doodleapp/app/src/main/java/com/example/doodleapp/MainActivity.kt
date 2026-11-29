package com.example.doodleapp


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class DrawingStroke(
    val points: List<Offset>,
    val color: Color,
    val width: Float
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                DoodleApp()
            }
        }
    }
}

@Composable
fun DoodleApp() {

    val strokes = remember { mutableStateListOf<DrawingStroke>() }

    var brushSize by remember { mutableFloatStateOf(8f) }

    var selectedColor by remember {
        mutableStateOf(Color.Black)
    }

    var isEraser by remember {
        mutableStateOf(false)
    }

    val colors = listOf(
        Color.Black,
        Color.Red,
        Color.Blue,
        Color.Green,
        Color.Yellow,
        Color.Magenta,
        Color.Cyan,
        Color(0xFFFF9800),
        Color(0xFF795548),
        Color(0xFF9C27B0)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp)
    ) {

        // App heading
        Text(
            text = "Doodle App",
            fontSize = 28.sp,
            color = Color(0xFF222222)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Brush size control
        Text(
            text = "Brush Size: ${brushSize.toInt()}",
            fontSize = 16.sp
        )

        Slider(
            value = brushSize,
            onValueChange = {
                brushSize = it
                isEraser = false
            },
            valueRange = 2f..40f
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Color selection
        Text(
            text = "Choose Brush Color",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            colors.forEach { color ->

                Box(
                    modifier = Modifier
                        .size(27.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(
                            width = if (selectedColor == color && !isEraser) 3.dp else 1.dp,
                            color = if (selectedColor == color && !isEraser)
                                Color.DarkGray else Color.LightGray,
                            shape = CircleShape
                        )
                        .clickable {
                            selectedColor = color
                            isEraser = false
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Button(
                onClick = {
                    isEraser = false
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!isEraser)
                        Color(0xFF455A64) else Color.Gray
                )
            ) {
                Text("Brush")
            }

            Button(
                onClick = {
                    isEraser = true
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isEraser)
                        Color(0xFF455A64) else Color.Gray
                )
            ) {
                Text("Eraser")
            }

        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            OutlinedButton(
                onClick = {
                    if (strokes.isNotEmpty()) {
                        strokes.removeAt(strokes.lastIndex)
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Undo")
            }

            OutlinedButton(
                onClick = {
                    strokes.clear()
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Clear Canvas")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Drawing canvas
        Text(
            text = "Drawing Area",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(
                    1.dp,
                    Color.LightGray,
                    RoundedCornerShape(12.dp)
                )
                .pointerInput(selectedColor, brushSize, isEraser) {

                    detectDragGestures(

                        onDragStart = { offset ->

                            val drawingColor =
                                if (isEraser) Color.White else selectedColor

                            strokes.add(
                                DrawingStroke(
                                    points = listOf(offset),
                                    color = drawingColor,
                                    width = if (isEraser) 35f else brushSize
                                )
                            )
                        },

                        onDrag = { change, _ ->

                            change.consume()

                            if (strokes.isNotEmpty()) {

                                val lastIndex = strokes.lastIndex
                                val currentStroke = strokes[lastIndex]

                                strokes[lastIndex] =
                                    currentStroke.copy(
                                        points = currentStroke.points +
                                                change.position
                                    )
                            }
                        }
                    )
                }
        ) {

            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {

                strokes.forEach { drawingStroke ->

                    if (drawingStroke.points.size == 1) {

                        drawCircle(
                            color = drawingStroke.color,
                            radius = drawingStroke.width / 2,
                            center = drawingStroke.points.first()
                        )

                    } else {

                        val path = Path().apply {

                            moveTo(
                                drawingStroke.points.first().x,
                                drawingStroke.points.first().y
                            )

                            drawingStroke.points.drop(1).forEach { point ->
                                lineTo(point.x, point.y)
                            }
                        }

                        drawPath(
                            path = path,
                            color = drawingStroke.color,
                            style = Stroke(
                                width = drawingStroke.width,
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Draw anything you like!",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }
}
