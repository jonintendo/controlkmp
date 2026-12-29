package com.control.sdl

expect class NativeBridge() {

    fun onEventReceived(message: String)
    fun sdlLogError(category: Int, fmt: String)
    fun sdlLog(fmt: String)
    fun sdlInitEvent(): Boolean
    fun sdlIniGamePad(): Boolean

    fun sdlFindGamePad(): String

    fun sdlTakeEvent()

    fun sdlStartNativeLoop()


}

//expect fun getNativeBridge(): NativeBridge

