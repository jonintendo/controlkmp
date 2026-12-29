package com.control.sdl


//actual fun getNativeBridge(): NativeBridge = JVMNativeBridge()

// shared/src/androidMain/kotlin/NativeBridge.kt
actual class NativeBridge actual constructor() {

    companion object {
        init {
//            System.loadLibrary("SDL3")
//            System.loadLibrary("main")
        }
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
