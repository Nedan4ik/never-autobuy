#include <jni.h>
#include <string>
#include "JniUtils.h"
#include "Cryptor.h"
#include "ItemSerializer.h"
#include "ItemDeserealizer.h"
#include <iostream>

#define debug(msg) do { std::cout << "[DEBUG] " << msg << std::endl; } while (0)

jmethodID getOrElseMethod(JNIEnv* env, jclass cls, const char* name, const char* sig, const char* elseName, const char* elseSig) {
    jmethodID method = env->GetMethodID(cls, name, sig);
    if (method == nullptr) {
        env->ExceptionClear();
        method = env->GetMethodID(cls, elseName, elseSig);
        if (method == nullptr) {
            env->ExceptionClear();
        }
    }
    return method;
}

jmethodID getOrElseStaticMethod(JNIEnv* env, jclass cls, const char* name, const char* sig, const char* elseName, const char* elseSig) {
    jmethodID method = env->GetStaticMethodID(cls, name, sig);
    if (method == nullptr) {
        env->ExceptionClear();
        method = env->GetStaticMethodID(cls, elseName, elseSig);
        if (method == nullptr) {
            env->ExceptionClear();
        }
    }
    return method;
}

jclass getOrElseClass(JNIEnv* env, const char* className, const char* elseClassName) {
    jclass cls = env->FindClass(className);
    if (cls == nullptr) {
        env->ExceptionClear();
        cls = env->FindClass(elseClassName);
        if (cls == nullptr) {
            env->ExceptionClear();
        }
    }
    return cls;
}

extern "C" {
    /*JNIEXPORT void JNICALL Java_ru_nedan_neverbuy_Test_testConfig(JNIEnv* env, jclass, jstring path) {
        const char* text = env->GetStringUTFChars(path, NULL);
        std::string fileName = std::string(text);
        env->ReleaseStringUTFChars(path, text);

        std::string fullPathStr = "./config/" + fileName + ".nvr";

        jstring fullPath = env->NewStringUTF(fullPathStr.c_str());

        jclass fileClass = env->FindClass("java/io/File");
        jmethodID fileCtor = env->GetMethodID(fileClass, "<init>", "(Ljava/lang/String;)V");

        jobject file = env->NewObject(fileClass, fileCtor, fullPath);
        jmethodID getParentFileMethod = env->GetMethodID(fileClass, "getParentFile", "()Ljava/io/File;");
        jobject parentFile = env->CallObjectMethod(file, getParentFileMethod);

        jmethodID existsMethod = env->GetMethodID(fileClass, "exists", "()Z");
        jboolean exists = env->CallBooleanMethod(parentFile, existsMethod);

        if (!exists) {
            jmethodID mkdirsMethod = env->GetMethodID(fileClass, "mkdirs", "()Z");
            env->CallBooleanMethod(parentFile, mkdirsMethod);
        }

        ItemSerializer serializer;
        serializer.createFile(env, file);
    }*/

    JNIEXPORT void JNICALL Java_ru_nedan_neverbuy_config1_GlobalConfig_loadConfig(JNIEnv* env, jclass, jstring string) {
		jclass fileClass = env->FindClass("java/io/File");
		jclass neverBuyClass = env->FindClass("ru/nedan/neverbuy/NeverBuy");
        jmethodID getInstance = env->GetStaticMethodID(neverBuyClass, "getInstance", "()Lru/nedan/neverbuy/NeverBuy;");

		jobject neverBuyInstance = env->CallStaticObjectMethod(neverBuyClass, getInstance);

        // EDIT
		jmethodID getAutoBuy = env->GetMethodID(neverBuyClass, "getAutoBuy", "()Lru/nedan/neverbuy/autobuy/AutoBuy;");
		jobject autoBuy = env->CallObjectMethod(neverBuyInstance, getAutoBuy);

        ItemDeserealizer deserealizer;
        deserealizer.loadConfig(env, autoBuy, decrypt(env, string));

		env->DeleteLocalRef(fileClass);
		env->DeleteLocalRef(neverBuyClass);
		env->DeleteLocalRef(autoBuy);
    }
}