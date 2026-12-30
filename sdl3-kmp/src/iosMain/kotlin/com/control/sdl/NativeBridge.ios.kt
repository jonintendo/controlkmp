@file:OptIn(ExperimentalForeignApi::class)

package com.control.sdl

import cnames.structs.SDL_Gamepad
import kotlinx.cinterop.*
import platform.Foundation.NSRunLoop
import platform.Foundation.NSRunLoopCommonModes
import platform.Foundation.NSThread
import platform.Foundation.NSTimer
import platform.darwin.dispatch_get_main_queue
import platform.darwin.dispatch_sync
import sdl3.*

/**
 * iOS has no JNI, so this calls SDL directly through cinterop (see sdl3.def).
 *
 * SDL must run on the main thread on iOS. Every function here can be called from any
 * thread and moves its work there.
 */
actual class NativeBridge actual constructor() {

    actual fun onEventReceived(message: String) {
        println("iOS caught event: $message")
    }

    actual fun sdlLogError(category: Int, fmt: String) = onMainThread {
        SDL_LogError(category, "%s (%s)", fmt, sdlError())
    }

    actual fun sdlLog(fmt: String) = onMainThread {
        SDL_Log("%s (%s)", fmt, sdlError())
    }

    // No SDL_INIT_VIDEO here: the app's own UI (Compose/UIKit) owns the window.
    actual fun sdlInitEvent(): Boolean = onMainThread { initSdl(SDL_INIT_EVENTS) }

    actual fun sdlIniGamePad(): Boolean = onMainThread { initSdl(SDL_INIT_GAMEPAD) }

    actual fun sdlFindGamePad(): String = onMainThread { SdlGamepad.openFirst() }

    actual fun sdlTakeEvent() {
        // Does nothing on the other platforms either.
    }

    /**
     * Starts delivering gamepad events to [onEventReceived], on the main thread.
     *
     * Unlike on desktop and Android this returns immediately: blocking the main thread
     * would freeze the UI, so a timer polls SDL instead.
     */
    actual fun sdlStartNativeLoop() = onMainThread { SdlGamepad.startPolling(::onEventReceived) }
}

/** The open gamepad and its event polling. Shared by all bridges; main thread only. */
private object SdlGamepad {
    private const val POLL_INTERVAL_SECONDS = 1.0 / 60

    private var gamepad: CPointer<SDL_Gamepad>? = null
    private var timer: NSTimer? = null
    private var listener: (String) -> Unit = {}
    private var leftX = 0
    private var leftY = 0

    fun openFirst(): String {
        if (gamepad == null) {
            val first = memScoped {
                val count = alloc<IntVar>()
                val ids = SDL_GetGamepads(count.ptr)
                val id = if (ids != null && count.value > 0) ids[0] else null
                SDL_free(ids)
                id
            }
            if (first != null) open(first)
        }
        val current = gamepad ?: return "none"
        return SDL_GetGamepadName(current)?.toKString() ?: "unknown"
    }

    fun startPolling(onEvent: (String) -> Unit) {
        listener = onEvent
        if (timer != null) return
        val newTimer = NSTimer.timerWithTimeInterval(POLL_INTERVAL_SECONDS, repeats = true) { poll() }
        // Common modes keep the events coming while the user scrolls or drags.
        NSRunLoop.mainRunLoop.addTimer(newTimer, NSRunLoopCommonModes)
        timer = newTimer
    }

    private fun open(id: SDL_JoystickID) {
        gamepad = SDL_OpenGamepad(id)
        if (gamepad == null) SDL_Log("Failed to open gamepad: %s", sdlError())
    }

    private fun poll() = memScoped {
        val event = alloc<SDL_Event>()
        while (SDL_PollEvent(event.ptr)) {
            handle(event)?.let(listener)
        }
    }

    /** Returns the message to deliver, with the same text as YourSourceHere.c, or null. */
    private fun handle(event: SDL_Event): String? {
        when (event.type) {
            // SDL only reports input from open gamepads, so open one that connects later.
            SDL_EVENT_GAMEPAD_ADDED -> if (gamepad == null) open(event.gdevice.which)

            SDL_EVENT_GAMEPAD_REMOVED -> {
                val current = gamepad
                if (current != null && SDL_GetGamepadID(current) == event.gdevice.which) {
                    SDL_CloseGamepad(current)
                    gamepad = null
                }
            }

            SDL_EVENT_GAMEPAD_BUTTON_DOWN, SDL_EVENT_GAMEPAD_BUTTON_UP ->
                return buttonName(event.gbutton.button.toInt())?.let { "Button: $it" }

            SDL_EVENT_GAMEPAD_AXIS_MOTION ->
                return axisMessage(event.gaxis.axis.toInt(), event.gaxis.value.toInt())
        }
        return null
    }

    private fun buttonName(button: Int): String? = when (button) {
        SDL_GAMEPAD_BUTTON_SOUTH -> "A"
        SDL_GAMEPAD_BUTTON_NORTH -> "Y"
        SDL_GAMEPAD_BUTTON_WEST -> "X"
        SDL_GAMEPAD_BUTTON_EAST -> "B"
        SDL_GAMEPAD_BUTTON_DPAD_DOWN -> "Baixo"
        SDL_GAMEPAD_BUTTON_DPAD_UP -> "Cima"
        SDL_GAMEPAD_BUTTON_DPAD_LEFT -> "Esquerda"
        SDL_GAMEPAD_BUTTON_DPAD_RIGHT -> "Direita"
        SDL_GAMEPAD_BUTTON_LEFT_SHOULDER -> "L1"
        SDL_GAMEPAD_BUTTON_LEFT_STICK -> "L Stick"
        SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER -> "R1"
        SDL_GAMEPAD_BUTTON_RIGHT_STICK -> "R Stick"
        SDL_GAMEPAD_BUTTON_BACK -> "Voltar"
        SDL_GAMEPAD_BUTTON_GUIDE -> "Guia"
        SDL_GAMEPAD_BUTTON_START -> "Start"
        else -> null
    }

    /** [value] ranges from -32768 to 32767. */
    private fun axisMessage(axis: Int, value: Int): String? {
        when (axis) {
            SDL_GAMEPAD_AXIS_LEFTX -> leftX = value
            SDL_GAMEPAD_AXIS_LEFTY -> leftY = value
            SDL_GAMEPAD_AXIS_RIGHTX -> return "Right stick X: $value"
            SDL_GAMEPAD_AXIS_RIGHTY -> return "Right stick Y: $value"
            SDL_GAMEPAD_AXIS_LEFT_TRIGGER -> return "Left trigger: $value"
            SDL_GAMEPAD_AXIS_RIGHT_TRIGGER -> return "Right trigger: $value"
            else -> return null
        }
        return "Left stick X: $leftX Y:$leftY"
    }
}

private fun initSdl(flags: SDL_InitFlags): Boolean {
    SDL_SetMainReady() // The app has its own main(), so SDL doesn't provide one.
    val ok = SDL_Init(flags)
    if (!ok) SDL_LogError(SDL_LOG_CATEGORY_APPLICATION.toInt(), "SDL_Init failed (%s)", sdlError())
    return ok
}

private fun sdlError(): String = SDL_GetError()?.toKString().orEmpty()

private fun <T> onMainThread(block: () -> T): T {
    if (NSThread.isMainThread) return block()
    var result: Result<T>? = null
    dispatch_sync(dispatch_get_main_queue()) { result = runCatching(block) }
    return result!!.getOrThrow()
}
