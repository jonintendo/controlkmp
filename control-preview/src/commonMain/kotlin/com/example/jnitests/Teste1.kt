package com.example.jnitests

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.control.sdl.NativeBridge
import com.joystick.ControlButton
import com.joystick.ControlScreen
import com.joystick.layouts.ControleServers
import com.joystick.layouts.ControleSwitch
import com.joystick.mapIcon
import com.joystick.playIcon
import com.joystick.screens.MapScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.newSingleThreadContext

// SDL only processes events on the thread that initialized it, so every SDL call
// (init, find gamepad and the blocking event loop) must run on this single thread.
@OptIn(DelicateCoroutinesApi::class, ExperimentalCoroutinesApi::class)
private val sdlThread = newSingleThreadContext("SDL")

@Composable
fun Teste1(){

    val myScope = CoroutineScope(sdlThread + SupervisorJob())
    val nativeJNI = NativeBridge()


    MaterialTheme {
        var showContent by remember { mutableStateOf(false) }
        var contentt by remember { mutableStateOf(@androidx.compose.runtime.Composable { Text("") }) }
        Column(
            modifier = Modifier
               // .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {

            Button(onClick = { myScope.launch { nativeJNI.sdlInitEvent() } }) {
                Text("Init Event")
            }

            Button(onClick = { myScope.launch { nativeJNI.sdlIniGamePad() } }) {
                Text("Init GamePad")
            }

            Button(onClick = { myScope.launch { nativeJNI.sdlFindGamePad() } }) {
                Text("Find Gamepad")
            }


            Button(onClick = {
                myScope.launch {
                    nativeJNI.sdlInitEvent()
                    nativeJNI.sdlIniGamePad()
                    nativeJNI.sdlFindGamePad()
                    nativeJNI.sdlStartNativeLoop()
                    // nativeJNI.sdlTakeEvent()
                }
            }) {
                Text("Take Event")
            }



            ControleServers(
                listOf(
                    ControlScreen(
                        "teste", mapIcon, {
                            ControleSwitch(
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),
                                listOf(
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                ),
                                listOf(
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                ),
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),

                                ControlScreen(
                                    "mapa", mapIcon,
                                    { MapScreen() }
                                ),

                                )
                        }
                    ),
                    ControlScreen(
                        "teste 2", playIcon, {
                            ControleSwitch(
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),
                                listOf(
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                ),
                                listOf(
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                    ControlButton({f,t->}),
                                ),
                                ControlButton({f,t->}),
                                ControlButton({f,t->}),

                                ControlScreen(
                                    "mapa", mapIcon,
                                    { MapScreen() }
                                ),

                                )
                        }
                    ),
                ))
        }
    }
}