package com.example.jnitests

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.joystick.ControlButton
import com.joystick.ControlScreen
import com.joystick.camIcon
import com.joystick.layouts.ControleView
import com.joystick.mapIcon
import com.joystick.screens.CamScreen
import com.joystick.screens.MapScreen
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun Teste2(){
    ControleView(
        listOf(
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
        ),
        listOf(
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
        ),
        mutableListOf(
            listOf(
                ControlButton({ f, t -> }),
                ControlButton({ f, t -> }),
                ControlButton({ f, t -> }),
            ),
            listOf(
                ControlButton({ f, t -> }),
                ControlButton({ f, t -> }),
                ControlButton({ f, t -> }),
            )
        ),
        listOf(
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
        ),
        listOf(
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
        ),
        listOf(
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
        ),
        listOf(
            ControlScreen("mapa", mapIcon, { MapScreen() }),
            ControlScreen("cam", camIcon, {
                CamScreen(
                    Modifier,
                    MutableStateFlow(ByteArray(0)),
                    {},
                    {},
                    {},
                    {},
                    {},
                    {},
                    {},
                )
            }),
            ControlScreen("mapa2", mapIcon, { MapScreen() }),
            ControlScreen("testes", mapIcon, { Text("ieeee") }),
        ),
        listOf(
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
            ControlButton({ f, t -> }),
        )
    )
}