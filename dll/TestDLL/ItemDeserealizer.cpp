#include "ItemDeserealizer.h"
#include "JNIUtils.h"
#include <iostream>

jobject ItemDeserealizer::deserealize(JNIEnv* env, jstring nbt) {
    jclass itemStackClass = getOrElseClass(env, "net/minecraft/item/ItemStack", "net/minecraft/class_1799");
    jclass nbtClass = getOrElseClass(env, "net/minecraft/nbt/NbtCompound", "net/minecraft/class_2487");
    jclass stringNbtReader = getOrElseClass(env, "net/minecraft/nbt/StringNbtReader", "net/minecraft/class_2522");

    jmethodID parseMethod = getOrElseStaticMethod(env, stringNbtReader, "parse", "(Ljava/lang/String;)Lnet/minecraft/nbt/NbtCompound;", "method_10718", "(Ljava/lang/String;)Lnet/minecraft/class_2487;");
    jmethodID fromNBT = getOrElseStaticMethod(env, itemStackClass, "fromNbt", "(Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/item/ItemStack;", "method_7915", "(Lnet/minecraft/class_2487;)Lnet/minecraft/class_1799;");
    jmethodID setCount = getOrElseMethod(env, itemStackClass, "setCount", "(I)V", "method_7939", "(I)V");

    jobject nbtObject = env->CallStaticObjectMethod(stringNbtReader, parseMethod, nbt);
    jobject itemStackObject = env->CallStaticObjectMethod(itemStackClass, fromNBT, nbtObject);
    env->CallVoidMethod(itemStackObject, setCount, 1);

    return itemStackObject;
}

void ItemDeserealizer::readItems(JNIEnv* env, jobject jsonObject, jobject autoBuy) {
    jclass autoBuyClass = env->GetObjectClass(autoBuy);

    // EDIT
    jclass priceMapClass = env->FindClass("ru/nedan/neverbuy/autobuy/PriceMap");
    jclass listClass = env->FindClass("java/util/List");

    // EDIT
    jclass collectItemClass = env->FindClass("ru/nedan/neverbuy/items/CollectItem");

    jclass setClass = env->FindClass("java/util/Set");
    jclass iteratorClass = env->FindClass("java/util/Iterator");
    jclass entryClass = env->FindClass("java/util/Map$Entry");


    // EDIT
    jmethodID putPrice = env->GetMethodID(priceMapClass, "putPrice", "(Lru/nedan/neverbuy/items/CollectItem;Ljava/math/BigDecimal;Ljava/math/BigDecimal;)V");

    jmethodID addMethod = env->GetMethodID(listClass, "add", "(Ljava/lang/Object;)Z");
    jmethodID clearMethod = env->GetMethodID(listClass, "clear", "()V");

    // EDIT
    jobject items = env->CallObjectMethod(autoBuy, env->GetMethodID(autoBuyClass, "getItems", "()Ljava/util/List;"));

    // EDIT
    jobject priceMap = env->CallObjectMethod(autoBuy, env->GetMethodID(autoBuyClass, "getPriceMap", "()Lru/nedan/neverbuy/autobuy/PriceMap;"));

    env->CallVoidMethod(items, clearMethod);
    if (env->ExceptionCheck()) {
        env->ExceptionDescribe();
        env->ExceptionClear();
    }

    jclass jsonObjectClass = env->FindClass("com/google/gson/JsonObject");
    jclass jsonElementClass = env->FindClass("com/google/gson/JsonElement");

    jmethodID entrySetMethod = env->GetMethodID(jsonObjectClass, "entrySet", "()Ljava/util/Set;");
    jobject entrySet = env->CallObjectMethod(jsonObject, entrySetMethod);

    jmethodID iteratorMethod = env->GetMethodID(setClass, "iterator", "()Ljava/util/Iterator;");
    jobject iterator = env->CallObjectMethod(entrySet, iteratorMethod);

    jmethodID hasNextMethod = env->GetMethodID(iteratorClass, "hasNext", "()Z");
    jmethodID nextMethod = env->GetMethodID(iteratorClass, "next", "()Ljava/lang/Object;");

    jmethodID getKeyMethod = env->GetMethodID(entryClass, "getKey", "()Ljava/lang/Object;");
    jmethodID getValueMethod = env->GetMethodID(entryClass, "getValue", "()Ljava/lang/Object;");

    jmethodID getAsJsonObjectMethod = env->GetMethodID(jsonElementClass, "getAsJsonObject", "()Lcom/google/gson/JsonObject;");
    jmethodID getAsStringMethod = env->GetMethodID(jsonObjectClass, "getAsString", "()Ljava/lang/String;");
    jmethodID getObjectMethod = env->GetMethodID(jsonObjectClass, "get", "(Ljava/lang/String;)Lcom/google/gson/JsonElement;");

    jmethodID collectItemCtor = env->GetMethodID(collectItemClass, "<init>", "()V");

    // EDIT
    jmethodID setNameMethod = env->GetMethodID(collectItemClass, "setName", "(Ljava/lang/String;)Lru/nedan/neverbuy/items/CollectItem;");

    // EDIT
    jmethodID setStackMethod = getOrElseMethod(env, collectItemClass, "setStack", "(Lnet/minecraft/item/ItemStack;)Lru/nedan/neverbuy/items/CollectItem;", "2143062976", "(Lnet/minecraft/class_1799;)L-167660937;");

    // EDIT
    jmethodID readMethod = env->GetMethodID(collectItemClass, "read", "(Lcom/google/gson/JsonObject;)V");

	jclass bdClass = env->FindClass("java/math/BigDecimal");

	jmethodID bigDecimalCtor = env->GetMethodID(bdClass, "<init>", "(Ljava/lang/String;)V");
	jobject oneHundred = env->NewObject(bdClass, bigDecimalCtor, env->NewStringUTF("100"));

    while (env->CallBooleanMethod(iterator, hasNextMethod)) {
        jobject entry = env->CallObjectMethod(iterator, nextMethod);
        jobject key = env->CallObjectMethod(entry, getKeyMethod);
        jobject value = env->CallObjectMethod(entry, getValueMethod);

        const char* keyStr = env->GetStringUTFChars((jstring)key, NULL);

        jobject itemObject = env->CallObjectMethod(value, getAsJsonObjectMethod);

        jobject stackNbt = env->CallObjectMethod(itemObject, getObjectMethod, env->NewStringUTF("stackNbt"));

        jstring stackNbtString = (jstring)env->CallObjectMethod(stackNbt, getAsStringMethod);

        jobject itemStack = deserealize(env, stackNbtString);
        jobject collectItem = env->NewObject(collectItemClass, collectItemCtor);

        env->CallObjectMethod(collectItem, setNameMethod, (jstring)key);
        env->CallObjectMethod(collectItem, setStackMethod, itemStack);
        env->CallVoidMethod(collectItem, readMethod, itemObject);

		env->CallVoidMethod(priceMap, putPrice, collectItem, oneHundred, oneHundred);

        env->CallBooleanMethod(items, addMethod, collectItem);
        env->DeleteLocalRef(entry);
        env->DeleteLocalRef(key);
        env->DeleteLocalRef(value);
    }
}

void ItemDeserealizer::parseConfig(JNIEnv* env, jobject jsonObject, jobject autoBuy) {
    jclass jsonObjectClass = env->FindClass("com/google/gson/JsonObject");

    jmethodID getMethod = env->GetMethodID(jsonObjectClass, "get", "(Ljava/lang/String;)Lcom/google/gson/JsonElement;");

    jclass jsonElementClass = env->FindClass("com/google/gson/JsonElement");
    jmethodID getAsJsonObjectMethod = env->GetMethodID(jsonElementClass, "getAsJsonObject", "()Lcom/google/gson/JsonObject;");

    jstring itemsKey = env->NewStringUTF("items");
    jobject itemsElement = env->CallObjectMethod(jsonObject, getMethod, itemsKey);
    jobject itemsObject = env->CallObjectMethod(itemsElement, getAsJsonObjectMethod);
    env->DeleteLocalRef(itemsKey);

    /*jclass settingClass = env->FindClass("ru/nedan/neverbuy/config/Setting");
    jmethodID parseMethod = env->GetMethodID(settingClass, "parse", "(Lcom/google/gson/JsonObject;)V");

    jint settingsSize = env->CallIntMethod(settingsList, sizeMethod);
    for (jint i = 0; i < settingsSize; ++i) {
        jobject setting = env->CallObjectMethod(settingsList, getListMethod, i);
        env->CallVoidMethod(setting, parseMethod, settingsObject);
        env->DeleteLocalRef(setting);
    }*/

    readItems(env, itemsObject, autoBuy);
}

void ItemDeserealizer::loadConfig(JNIEnv* env, jobject autoBuy, jstring string) {
    jclass jsonParserClass = env->FindClass("com/google/gson/JsonParser");
    jmethodID jsonParserCtor = env->GetMethodID(jsonParserClass, "<init>", "()V");
    jobject jsonParser = env->NewObject(jsonParserClass, jsonParserCtor);
    jmethodID parseMethod = env->GetMethodID(jsonParserClass, "parse", "(Ljava/lang/String;)Lcom/google/gson/JsonElement;");
    jobject jsonElement = env->CallObjectMethod(jsonParser, parseMethod, string);

    jclass jsonElementClass = env->FindClass("com/google/gson/JsonElement");
    jmethodID getAsJsonObjectMethod = env->GetMethodID(jsonElementClass, "getAsJsonObject", "()Lcom/google/gson/JsonObject;");
    jobject jsonObject = env->CallObjectMethod(jsonElement, getAsJsonObjectMethod);

    if (jsonObject != nullptr) {
        parseConfig(env, jsonObject, autoBuy);
    }
    else {
        std::cout << "Ошибка: JSON-файл пуст или некорректен." << std::endl;
    }

    env->DeleteLocalRef(jsonParserClass);
}

//void ItemDeserealizer::loadConfig(JNIEnv* env, jobject file, jobject autobuy) {
//    jclass fileReaderClass = env->FindClass("java/io/FileReader");
//    jmethodID fileReaderCtor = env->GetMethodID(fileReaderClass, "<init>", "(Ljava/io/File;)V");
//    jobject fileReader = env->NewObject(fileReaderClass, fileReaderCtor, file);
//
//    jclass bufferedReaderClass = env->FindClass("java/io/BufferedReader");
//    jmethodID bufferedReaderCtor = env->GetMethodID(bufferedReaderClass, "<init>", "(Ljava/io/Reader;)V");
//    jobject bufferedReader = env->NewObject(bufferedReaderClass, bufferedReaderCtor, fileReader);
//
//    jclass stringBuilderClass = env->FindClass("java/lang/StringBuilder");
//    jmethodID stringBuilderCtor = env->GetMethodID(stringBuilderClass, "<init>", "()V");
//    jobject stringBuilder = env->NewObject(stringBuilderClass, stringBuilderCtor);
//
//    jmethodID readLineMethod = env->GetMethodID(bufferedReaderClass, "readLine", "()Ljava/lang/String;");
//    jmethodID appendMethod = env->GetMethodID(stringBuilderClass, "append", "(Ljava/lang/String;)Ljava/lang/StringBuilder;");
//
//    while (true) {
//        jobject line = env->CallObjectMethod(bufferedReader, readLineMethod);
//        if (line == nullptr) break;
//        env->CallObjectMethod(stringBuilder, appendMethod, line);
//        env->DeleteLocalRef(line);
//    }
//
//    jmethodID toStringMethod = env->GetMethodID(stringBuilderClass, "toString", "()Ljava/lang/String;");
//    jstring encryptedData = (jstring)env->CallObjectMethod(stringBuilder, toStringMethod);
//
//    jclass jsonParserClass = env->FindClass("com/google/gson/JsonParser");
//    jmethodID jsonParserCtor = env->GetMethodID(jsonParserClass, "<init>", "()V");
//    jobject jsonParser = env->NewObject(jsonParserClass, jsonParserCtor);
//    jmethodID parseMethod = env->GetMethodID(jsonParserClass, "parse", "(Ljava/lang/String;)Lcom/google/gson/JsonElement;");
//    jobject jsonElement = env->CallObjectMethod(jsonParser, parseMethod, encryptedData);
//
//    jclass jsonElementClass = env->FindClass("com/google/gson/JsonElement");
//    jmethodID getAsJsonObjectMethod = env->GetMethodID(jsonElementClass, "getAsJsonObject", "()Lcom/google/gson/JsonObject;");
//    jobject jsonObject = env->CallObjectMethod(jsonElement, getAsJsonObjectMethod);
//
//    if (jsonObject != nullptr) {
//        parseConfig(env, jsonObject, autobuy);
//    }
//    else {
//        std::cout << "Ошибка: JSON-файл пуст или некорректен." << std::endl;
//    }
//
//    jmethodID closeMethod = env->GetMethodID(bufferedReaderClass, "close", "()V");
//    env->CallVoidMethod(bufferedReader, closeMethod);
//
//    env->DeleteLocalRef(fileReaderClass);
//    env->DeleteLocalRef(fileReader);
//    env->DeleteLocalRef(bufferedReaderClass);
//    env->DeleteLocalRef(bufferedReader);
//    env->DeleteLocalRef(stringBuilderClass);
//    env->DeleteLocalRef(stringBuilder);
//    env->DeleteLocalRef(jsonParserClass);
//    env->DeleteLocalRef(jsonParser);
//    env->DeleteLocalRef(jsonElementClass);
//    env->DeleteLocalRef(jsonElement);
//    env->DeleteLocalRef(jsonObject);
//}