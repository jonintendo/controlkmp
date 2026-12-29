package com.example.jnitests

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun DroneView() {

    val boxShape = RoundedCornerShape(12.dp)
    Column() {
        Box(
            Modifier
                .padding(20.dp)
                .fillMaxWidth()
                .fillMaxHeight(0.7f)
                .background(color = Color.Blue)
        ) {

        }

        Row(
            Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {


            Box(
                Modifier.padding(5.dp)
                    .background(color = Color.LightGray)
                    .fillMaxWidth(0.5f)
                    .fillMaxHeight()
            ) {
//mapa
            }
            Column() {

                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .border(
                            BorderStroke(2.dp, Color.Gray),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(16.dp)
                ) {
                    // Title that overlays the border
                    Box(
                        modifier = Modifier
                            .offset(y = (-28).dp) // Adjust to sit on the line
                            .padding(horizontal = 8.dp)
                        // Tip: Add a solid background to the Box if the title clashes with the border line
                    ) {
                        Text(text = "Title", color = Color.Black)
                    }

                    // Main Box Content Goes Here
                    Text(text = "Your content goes here", modifier = Modifier.padding(top = 8.dp))
                }


                Row() {
                    Column(
                        Modifier
                            .background(color = Color.Green),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(onClick = { }) {
                            Text("View unico")
                        }
                        Button(onClick = {}) {
                            Text("View duplo")
                        }
                        Button(onClick = {}) {
                            Text("View triplo")
                        }
                    }

                    Column(
                        Modifier
                            .background(color = Color.Green),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(onClick = { }) {
                            Text("View unico")
                        }
                        Button(onClick = {}) {
                            Text("View duplo")
                        }
                        Button(onClick = {}) {
                            Text("View triplo")
                        }
                    }

                    Column(
                        Modifier
                            .background(color = Color.Green),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Button(onClick = { }) {
                            Text("View unico")
                        }
                        Button(onClick = {}) {
                            Text("View duplo")
                        }
                        Button(onClick = {}) {
                            Text("View triplo")
                        }
                    }
                }
            }
        }
    }
}