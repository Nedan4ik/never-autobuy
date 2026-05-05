#pragma once

#include <jni.h>

jmethodID getOrElseMethod(JNIEnv* env, jclass cls, const char* name, const char* sig, const char* elseName, const char* elseSig);
jmethodID getOrElseStaticMethod(JNIEnv* env, jclass cls, const char* name, const char* sig, const char* elseName, const char* elseSig);
jclass getOrElseClass(JNIEnv* env, const char* className, const char* elseName);