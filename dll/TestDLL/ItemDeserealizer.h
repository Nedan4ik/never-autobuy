#pragma once
#include <jni.h>

class ItemDeserealizer
{
public:
	void readItems(JNIEnv* env, jobject jsonObject, jobject autoBuy);
	jobject deserealize(JNIEnv* env, jstring nbt);
	void parseConfig(JNIEnv* env, jobject jsonObject, jobject autoBuy);
	void loadConfig(JNIEnv* env, jobject autobuy, jstring string);
};