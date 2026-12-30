package com.control.sdl

import kotlin.test.Test
import kotlin.test.assertTrue

/** Runs on the simulator, which proves SDL is really embedded in the klib and starts. */
class NativeBridgeTest {

    @Test
    fun sdlStartsAndLooksForGamepads() {
        val bridge = NativeBridge()
        assertTrue(bridge.sdlInitEvent(), "SDL events failed to start")
        assertTrue(bridge.sdlIniGamePad(), "SDL gamepad support failed to start")
        assertTrue(bridge.sdlFindGamePad().isNotEmpty())
    }
}
