cmake_minimum_required(VERSION 3.6)

project(my_app)

# On Android the NDK already provides jni.h, and FindJNI can't locate a desktop JDK there.
if(NOT ANDROID)
    find_package(JNI REQUIRED)
endif()

if(NOT TARGET SDL3::SDL3)
    find_package(SDL3 CONFIG REQUIRED)
endif()

add_library(main SHARED
    YourSourceHere.c
)
target_link_libraries(main PRIVATE SDL3::SDL3)
if(NOT ANDROID)
    target_link_libraries(main PRIVATE JNI::JNI)
    target_include_directories(main PRIVATE ${JNI_INCLUDE_DIRS})
endif()
