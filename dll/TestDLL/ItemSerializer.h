#pragma once
#include <jni.h>

class ItemSerializer
{
public:
	void saveItems(JNIEnv* env, jobject autoBuy, jobject jsonObject);
	void saveItem(JNIEnv* env, jobject item, jobject itemObject);
	jstring serialize(JNIEnv* env, jobject itemStack);
	void createFile(JNIEnv* env, jobject file);
};

