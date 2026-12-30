package com.example.jnitests

import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
//import androidx.compose.ui.tooling.preview.Preview
import com.control.sdl.NativeBridge

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        // Loads SDL3 + main and prepares SDL's Java side for this plain Compose activity.
        NativeBridge.setup(this)

        setContent {
            App()
        }
    }

    // Android delivers gamepad input to the focused activity; NativeBridge forwards it to SDL.
    // Anything SDL doesn't handle goes to Compose as usual.
    override fun dispatchKeyEvent(event: KeyEvent): Boolean =
        NativeBridge.dispatchKeyEvent(event) || super.dispatchKeyEvent(event)

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean =
        NativeBridge.dispatchGenericMotionEvent(event) || super.dispatchGenericMotionEvent(event)
}

//@Preview
@Composable
fun AppAndroidPreview() {
    App()
}
