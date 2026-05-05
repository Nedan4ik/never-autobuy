#pragma once
#include <jni.h>

jstring encrypt(JNIEnv* env, jstring plainTextJava);
jstring decrypt(JNIEnv* env, jstring cipherTextJava);