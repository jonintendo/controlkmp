package com.example.jnitests

import androidx.compose.runtime.Composable
import com.joystick.ControlButton
import com.joystick.ControlScreen
import com.joystick.layouts.ControleSwitch
import com.joystick.mapIcon
import com.joystick.screens.MapScreen

@Composable
fun Teste3() {

    ControleSwitch(
        ControlButton({ f, t -> }),
        ControlButton({ f, t -> }),
        ControlButton({ f, t -> }),
        ControlButton({ f, t -> }),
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
        ControlButton({ f, t -> }),
        ControlButton({ f, t -> }),

        ControlScreen(
            "mapa", mapIcon,
            { MapScreen() }
        )

    )


}