package com.control.sdl

import android.app.Activity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import org.libsdl.app.SDL
import org.libsdl.app.SDLControllerManager


//actual fun getNativeBridge(): NativeBridge = JVMNativeBridge()

// shared/src/androidMain/kotlin/NativeBridge.kt
actual class NativeBridge actual constructor() {

    companion object {
        init {
            System.loadLibrary("SDL3")
            System.loadLibrary("main")
        }

        /**
         * Prepares SDL's Java side. SDL normally does this inside SDLActivity; call it from
         * your activity's onCreate, or every SDL_Init fails with "JNI is not ready".
         */
        fun setup(activity: Activity) {
            SDL.setupJNI()
            SDL.initialize()       // resets SDL's Java state, including the context...
            SDL.setContext(activity) // ...so the context has to be set afterwards.
        }

        /**
         * Forwards gamepad key events to SDL so they arrive as SDL_EVENT_GAMEPAD_* events.
         * Returns true if SDL handled the event; otherwise pass it on to super.
         */
        fun dispatchKeyEvent(event: KeyEvent): Boolean {
            val deviceId = event.deviceId
            if (!SDLControllerManager.isDeviceSDLJoystick(deviceId)) return false
            return when (event.action) {
                KeyEvent.ACTION_DOWN -> SDLControllerManager.onNativePadDown(deviceId, event.keyCode)
                KeyEvent.ACTION_UP -> SDLControllerManager.onNativePadUp(deviceId, event.keyCode)
                else -> false
            }
        }

        /**
         * Forwards joystick motion (sticks, triggers, d-pad axes) to SDL.
         * Returns true if SDL handled the event; otherwise pass it on to super.
         */
        fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
            event.isFromSource(InputDevice.SOURCE_JOYSTICK) &&
                SDLControllerManager.handleJoystickMotionEvent(event)
    }

    actual fun onEventReceived(message: String) {
        println("Java caught event: $message")
    }

    actual fun sdlLogError(category: Int, fmt: String) = SDL_LogError(category, fmt)
    actual fun sdlLog(fmt: String) = SDL_Log(fmt)
    actual fun sdlInitEvent() = SDL_InitEvent()
    actual fun sdlIniGamePad() = SDL_IniGamePad()
    actual fun sdlFindGamePad() = SDL_FindGamePad()
    actual fun sdlTakeEvent() = SDL_TakeEvent()

    actual fun sdlStartNativeLoop() = SDL_StartNativeLoop()

    private external fun SDL_LogError(category: Int, fmt: String)

    private external fun SDL_Log(fmt: String)

    private external fun SDL_InitEvent(): Boolean

    private external fun SDL_IniGamePad(): Boolean

    private external fun SDL_FindGamePad(): String

    private external fun SDL_TakeEvent()

    private external fun SDL_StartNativeLoop()

}
