package com.example.jnitests

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.IconButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import controlkmp.control_preview.generated.resources.Res
import controlkmp.control_preview.generated.resources.empty
import controlkmp.control_preview.generated.resources.trash
import org.jetbrains.compose.resources.painterResource

@Composable
fun DronesView() {

    var drones = remember { mutableStateListOf("Drone") }
    val scrollState = rememberScrollState()

    Row(
        Modifier
            .safeDrawingPadding(),
        horizontalArrangement = Arrangement.SpaceBetween

        //    .size(300.dp, 200.dp)
    ) {
        Column(
            Modifier
                .padding(20.dp)
                .fillMaxHeight()
                .width(200.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        )
        {
            Column(
                Modifier
                    .padding(bottom = 20.dp)
                    .background(color = Color.Yellow)
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(23.dp)
            ) {
                drones.mapIndexed { index, value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = {}, Modifier
                                .size(130.dp, 40.dp)
                        ) {
                            Row(
                                Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(value)

                                Image(
                                    painter = painterResource(
                                        resource = Res.drawable.empty
                                    ),
                                    contentDescription = "",
                                    modifier = Modifier.fillMaxHeight()
                                )
                            }
                        }

                        IconButton(
                            onClick = { drones.removeAt(index) },
                            Modifier
                                .size(30.dp, 30.dp)
                        ) {

                            Image(
                                painter = painterResource(
                                    resource = Res.drawable.trash
                                ),
                                contentDescription = "",
                                modifier = Modifier.fillMaxHeight()
                            )

                        }
                    }


                }

            }

            Button(onClick = { drones.add("drone ${drones.size + 1}") })
            {
                Text("Cadastrar Drone")
            }
            Column(
                Modifier
                    .height(200.dp)
                    .background(color = Color.Green)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(onClick = { }) {
                    Text("View unico")
                }
                Button(onClick = { }) {
                    Text("View duplo")
                }
                Button(onClick = {}) {
                    Text("View triplo")
                }
            }
        }

        Box(
            Modifier
                .padding(20.dp)
                .background(color = Color.Red)
                .fillMaxSize()
        )

        {

            DroneView()
        }

    }

}