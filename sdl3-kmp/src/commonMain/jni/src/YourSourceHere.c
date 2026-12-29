#include <SDL3/SDL.h>
#include <SDL3/SDL_main.h>

/* !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! */
/*                                                       */
/* Remove this source, and replace with your SDL sources */
/*                                                       */
/* !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! */


#include <jni.h>

int main(int argc, char *argv[]) {
    (void) argc;
    (void) argv;
}


void sdl_loop(JNIEnv *env, jobject thiz, jmethodID mid, jstring msg) {
    bool active = true;

    SDL_Event event;
    int x = 0;
    int y= 0;
    while (active) {

        if (SDL_WaitEvent(&event)) {
            char buffer[100];

            switch (event.type) {
                case SDL_EVENT_GAMEPAD_ADDED:
                    SDL_Log("Added device Gamepad");
                    break;
                case SDL_EVENT_JOYSTICK_ADDED:
                    SDL_Log("Added device Joystick");
                    break;
                case SDL_EVENT_JOYSTICK_REMOVED:
                    SDL_Log("Removed device");
                    break;
                case SDL_EVENT_FINGER_DOWN:
                    SDL_Log("Quitting SDL\n");
                    active = false;
                    break;

                case SDL_EVENT_GAMEPAD_BUTTON_DOWN:
                case SDL_EVENT_GAMEPAD_BUTTON_UP:

                    switch (event.gbutton.button) {
                        case SDL_GAMEPAD_BUTTON_SOUTH:
                            sprintf(buffer, "Button: %s", "A");
                            break;

                        case SDL_GAMEPAD_BUTTON_NORTH:
                            sprintf(buffer, "Button: %s", "Y");
                            break;

                        case SDL_GAMEPAD_BUTTON_WEST:
                            sprintf(buffer, "Button: %s", "X");
                            break;

                        case SDL_GAMEPAD_BUTTON_EAST:
                            sprintf(buffer, "Button: %s", "B");
                            break;

                        case SDL_GAMEPAD_BUTTON_DPAD_DOWN:
                            sprintf(buffer, "Button: %s", "Baixo");
                            break;

                        case SDL_GAMEPAD_BUTTON_DPAD_UP:
                            sprintf(buffer, "Button: %s", "Cima");
                            break;

                        case SDL_GAMEPAD_BUTTON_DPAD_LEFT:
                            sprintf(buffer, "Button: %s", "Esquerda");
                            break;
                        case SDL_GAMEPAD_BUTTON_DPAD_RIGHT:
                            sprintf(buffer, "Button: %s", "Direita");
                            break;


                        case SDL_GAMEPAD_BUTTON_LEFT_SHOULDER:
                            sprintf(buffer, "Button: %s", "L1");
                            break;
                        case SDL_GAMEPAD_BUTTON_LEFT_STICK:
                            sprintf(buffer, "Button: %s", "L Stick");
                            break;

                        case SDL_GAMEPAD_BUTTON_RIGHT_SHOULDER:
                            sprintf(buffer, "Button: %s", "R1");
                            break;
                        case SDL_GAMEPAD_BUTTON_RIGHT_STICK:
                            sprintf(buffer, "Button: %s", "R Stick");
                            break;

                        case SDL_GAMEPAD_BUTTON_BACK:
                            sprintf(buffer, "Button: %s", "Voltar");
                            break;
                        case SDL_GAMEPAD_BUTTON_GUIDE:
                            sprintf(buffer, "Button: %s", "Guia");
                            break;
                        case SDL_GAMEPAD_BUTTON_START:
                            sprintf(buffer, "Button: %s", "Start");
                            break;
                    }
                    //SDL_Log("event: %s button: %s", event.type, SDL_GamepadButton .event.gbutton.button);
                    SDL_Log("button: %s", buffer);
                    msg = (*env)->NewStringUTF(env, buffer);
                    (*env)->CallVoidMethod(env, thiz, mid, msg);

                    break;
                case SDL_EVENT_GAMEPAD_AXIS_MOTION:
                    // Value ranges from -32768 to 32767
                    switch (event.gaxis.axis) {
                        case SDL_GAMEPAD_AXIS_LEFTX:
                           // sprintf(buffer, "Left stick X: %d", event.gaxis.value);
                            x=event.gaxis.value;
                            sprintf(buffer, "Left stick X: %d Y:%d", x,y);
                            break;
                        case SDL_GAMEPAD_AXIS_LEFTY:
                            //sprintf(buffer, "Left stick Y: %d", event.gaxis.value);
                            y=event.gaxis.value;
                            sprintf(buffer, "Left stick X: %d Y:%d", x,y);
                            break;
                        case SDL_GAMEPAD_AXIS_RIGHTY:
                            sprintf(buffer, "Right stick Y: %d", event.gaxis.value);
                            break;
                        case SDL_GAMEPAD_AXIS_RIGHTX:
                            sprintf(buffer, "Right stick X: %d", event.gaxis.value);
                            break;
                        case SDL_GAMEPAD_AXIS_LEFT_TRIGGER:
                            sprintf(buffer, "Left trigger: %d", event.gaxis.value);
                            break;
                        case SDL_GAMEPAD_AXIS_RIGHT_TRIGGER:
                            sprintf(buffer, "Right trigger: %d", event.gaxis.value);
                            break;
                    }
                    SDL_Log("button: %s", buffer);
                    msg = (*env)->NewStringUTF(env, buffer);
                    (*env)->CallVoidMethod(env, thiz, mid, msg);
                    break;
                default:
                    //                    char buffer[50];
                    //                    sprintf(buffer, "%d", event.type);
                    //                    SDL_Log("%s", buffer);
                    break;
            }

            //(*env)->CallVoidMethod(env, thiz, mid, msg);
        }
    }
}


JNIEXPORT void JNICALL
Java_com_control_sdl_NativeBridge_SDL_1StartNativeLoop(JNIEnv
*env,
jobject thiz
) {

// 1. Find the Java class
jclass cls = (*env)->GetObjectClass(env, thiz);

// 2. Find the Java method ID (method name, signature)
jmethodID mid = (*env)->GetMethodID(env, cls, "onEventReceived", "(Ljava/lang/String;)V");

// 3. Create arguments (if any)
jstring msg = (*env)->NewStringUTF(env, "Hello from C!");

// 4. Call the Java method
printf("C: Triggering event...\n");
(*env)->
CallVoidMethod(env, thiz, mid, msg
);

sdl_loop(env, thiz, mid, msg
);
}


JNIEXPORT void JNICALL
Java_com_control_sdl_NativeBridge_SDL_1LogError(JNIEnv *env, jobject thiz, jint category, jstring fmt) {
    // A jstring is a Java object reference, not a char*: convert it before using it in C.
    const char *text = (*env)->GetStringUTFChars(env, fmt, NULL);
    SDL_LogError(category, "%s (%s)", text, SDL_GetError());
    (*env)->ReleaseStringUTFChars(env, fmt, text);
}

JNIEXPORT jboolean

JNICALL
Java_com_control_sdl_NativeBridge_SDL_1InitEvent(JNIEnv *env, jobject thiz) {
    if (!SDL_Init(SDL_INIT_EVENTS | SDL_INIT_VIDEO)) {
        SDL_LogError(SDL_LOG_CATEGORY_APPLICATION, "SDL_Init failed (%s)", SDL_GetError());
        return false;
    } else {
        return true;
    }
}

JNIEXPORT jboolean

JNICALL
Java_com_control_sdl_NativeBridge_SDL_1IniGamePad(JNIEnv *env, jobject thiz) {
    if (!SDL_Init(SDL_INIT_GAMEPAD)) {
        SDL_Log("SDL_Init failed: %s", SDL_GetError());
        //return 1;
        SDL_LogError(SDL_LOG_CATEGORY_APPLICATION, "sem controle");
        return false;
    } else {
        return true;
    }
}

JNIEXPORT void JNICALL
Java_com_control_sdl_NativeBridge_SDL_1Log(JNIEnv *env, jobject thiz, jstring fmt) {
    const char *text = (*env)->GetStringUTFChars(env, fmt, NULL);
    SDL_Log("%s (%s)", text, SDL_GetError());
    (*env)->ReleaseStringUTFChars(env, fmt, text);
}

JNIEXPORT jstring

JNICALL
Java_com_control_sdl_NativeBridge_SDL_1FindGamePad(JNIEnv *env, jobject thiz) {
    int count = 0;
    SDL_JoystickID *ids = SDL_GetGamepads(&count);
    SDL_Gamepad *gamepad = NULL;

    // Iterate over the list of gamepads
    for (int i = 0; i < count; i++) {
        SDL_Gamepad *gamepd = SDL_OpenGamepad(ids[i]);
        if (gamepad == NULL) {
            gamepad = gamepd;
        }

        SDL_Log("Gamepad connected: %s", SDL_GetGamepadName(gamepd));

        // Close the other gamepads
        if (i > 0) {
            SDL_CloseGamepad(gamepd);
        }
    }
    SDL_free(ids);

    // Java expects a jstring, so C strings must be converted with NewStringUTF.
    if (!gamepad) {
        SDL_Log("Failed to open gamepad: %s", SDL_GetError());
        SDL_Quit();
        return (*env)->NewStringUTF(env, "none");
    } else {
        const char *name = SDL_GetGamepadName(gamepad);
        return (*env)->NewStringUTF(env, name ? name : "unknown");
    }
}

JNIEXPORT void JNICALL
Java_com_control_sdl_NativeBridge_SDL_1TakeEvent(JNIEnv
*env,
jobject thiz
) {
// sdl_loop();
}


