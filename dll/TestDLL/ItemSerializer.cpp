#include "ItemSerializer.h"
#include "JNIUtils.h"
#include "Cryptor.h"

void ItemSerializer::saveItems(JNIEnv* env, jobject autoBuy, jobject jsonObject) {
    jclass autoBuyClass = env->GetObjectClass(autoBuy);

    jclass abListClass = env->FindClass("ru/nedan/neverbuy/autobuy/ABList");
    jmethodID abItemsGetter = env->GetStaticMethodID(abListClass, "getAB_ITEMS", "()Ljava/util/List;");
    jobject itemList = env->CallStaticObjectMethod(abListClass, abItemsGetter);
    jclass listClass = env->FindClass("java/util/List");
    jmethodID sizeMethod = env->GetMethodID(listClass, "size", "()I");
    jmethodID getMethod = env->GetMethodID(listClass, "get", "(I)Ljava/lang/Object;");

    jint size = env->CallIntMethod(itemList, sizeMethod);

    jclass abItemClass = env->FindClass("ru/nedan/neverbuy/items/CollectItem");
    jmethodID getStackMethod = env->GetMethodID(abItemClass, "getStack", "()Lnet/minecraft/item/ItemStack;");

    if (getStackMethod == nullptr) {
        env->ExceptionClear();
        getStackMethod = env->GetMethodID(abItemClass, "getStack", "()Lnet/minecraft/class_1799;");
    }
    if (getStackMethod == nullptr) {
        env->ExceptionDescribe();
        return;
    }

    jclass jsonObjectClass = env->FindClass("com/google/gson/JsonObject");
    //jobject itemsObject = env->NewObject(jsonObjectClass, env->GetMethodID(jsonObjectClass, "<init>", "()V"));

    jfieldID priceMapField = env->GetFieldID(autoBuyClass, "priceMap", "Lru/nedan/neverbuy/autobuy/PriceMap;");
    jobject priceMap = env->GetObjectField(autoBuy, priceMapField);

    jclass pairClass = env->FindClass("ru/nedan/neverbuy/utils/Pair");
    jclass priceMapClass = env->GetObjectClass(priceMap);

    jmethodID getPriceMethod = env->GetMethodID(priceMapClass, "getPrice", "(Lru/nedan/neverbuy/items/CollectItem;)Lru/nedan/neverbuy/utils/Pair;");
    jmethodID getLeft = env->GetMethodID(pairClass, "getLeft", "()Ljava/lang/Object;");
    jmethodID getRight = env->GetMethodID(pairClass, "getRight", "()Ljava/lang/Object;");

    jmethodID addMethod = env->GetMethodID(jsonObjectClass, "add", "(Ljava/lang/String;Lcom/google/gson/JsonElement;)V");
    jmethodID addStringMethod = env->GetMethodID(jsonObjectClass, "addProperty", "(Ljava/lang/String;Ljava/lang/String;)V");
    jmethodID addNumberMethod = env->GetMethodID(jsonObjectClass, "addProperty", "(Ljava/lang/String;Ljava/lang/Number;)V");

    for (int i = 0; i < size; i++) {
        jobject item = env->CallObjectMethod(itemList, getMethod, i);

        if (env->ExceptionCheck()) {
            env->ExceptionDescribe();
            env->ExceptionClear();
            break;
        }

        if (item == nullptr) {
            continue;
        }

        jobject stack = env->CallObjectMethod(item, getStackMethod);
        jstring serializedItem = serialize(env, stack);
        env->DeleteLocalRef(stack);

        jmethodID getNameMethod = env->GetMethodID(abItemClass, "getName", "()Ljava/lang/String;");
        jstring name = (jstring)env->CallObjectMethod(item, getNameMethod);

        const char* nameStr = env->GetStringUTFChars(name, NULL);
        const char* serializedStr = env->GetStringUTFChars(serializedItem, NULL);

        jobject itemObject = env->NewObject(jsonObjectClass, env->GetMethodID(jsonObjectClass, "<init>", "()V"));

        jstring serializedKey = env->NewStringUTF("stackNbt");
        env->CallVoidMethod(itemObject, addStringMethod, serializedKey, serializedItem);
        env->DeleteLocalRef(serializedKey);

        saveItem(env, item, itemObject);

        env->CallVoidMethod(jsonObject, addMethod, name, itemObject);

        env->ReleaseStringUTFChars(name, nameStr);
        env->ReleaseStringUTFChars(serializedItem, serializedStr);

        env->DeleteLocalRef(item);
        env->DeleteLocalRef(serializedItem);
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(itemObject);
    }
}

void ItemSerializer::saveItem(JNIEnv* env, jobject item, jobject itemObject) {
    jclass itemClass = env->GetObjectClass(item);
    jclass jsonObjectClass = env->GetObjectClass(itemObject);
    jclass jsonArrayClass = env->FindClass("com/google/gson/JsonArray");
    jclass listClass = env->FindClass("java/util/List");

    jmethodID sizeMethod = env->GetMethodID(listClass, "size", "()I");
    jmethodID getMethod = env->GetMethodID(listClass, "get", "(I)Ljava/lang/Object;");
    jmethodID isEmptyMethod = env->GetMethodID(listClass, "isEmpty", "()Z");

    jmethodID addJsonArray = env->GetMethodID(jsonArrayClass, "add", "(Lcom/google/gson/JsonElement;)V");
    jmethodID addStringJsonArray = env->GetMethodID(jsonArrayClass, "add", "(Ljava/lang/String;)V");

    jmethodID addMethod = env->GetMethodID(jsonObjectClass, "add", "(Ljava/lang/String;Lcom/google/gson/JsonElement;)V");
    jmethodID addStringMethod = env->GetMethodID(jsonObjectClass, "addProperty", "(Ljava/lang/String;Ljava/lang/String;)V");
    jmethodID addNumberMethod = env->GetMethodID(jsonObjectClass, "addProperty", "(Ljava/lang/String;Ljava/lang/Number;)V");

    jmethodID jsonObjectConstructor = env->GetMethodID(jsonObjectClass, "<init>", "()V");
    jmethodID jsonArrayConstructor = env->GetMethodID(jsonArrayClass, "<init>", "()V");

    jclass doubleClass = env->FindClass("java/lang/Double");
    jmethodID doubleConstructor = env->GetMethodID(doubleClass, "<init>", "(D)V");

    jclass integerClass = env->FindClass("java/lang/Integer");
    jmethodID integerConstructor = env->GetMethodID(integerClass, "<init>", "(I)V");

    { // Saving tag
        jmethodID getTag = env->GetMethodID(itemClass, "getTag", "()Ljava/lang/String;");
        jstring tag = (jstring)env->CallObjectMethod(item, getTag);

        if (tag != nullptr) {
            env->CallVoidMethod(itemObject, addStringMethod, env->NewStringUTF("tag"), tag);
            env->DeleteLocalRef(tag);
        }
    }

    { // Save attributes
        jclass attrDataClass = env->FindClass("ru/nedan/neverbuy/items/data/AttributeData");
        jmethodID getAttributesData = env->GetMethodID(itemClass, "getAttributesData", "()Ljava/util/List;");
        jobject attributesData = env->CallObjectMethod(item, getAttributesData);

        if (!env->CallBooleanMethod(attributesData, isEmptyMethod)) {
            jmethodID getAttribute = getOrElseMethod(env, attrDataClass, "getAttribute", "()Lnet/minecraft/entity/attribute/EntityAttribute;", "getAttribute", "()Lnet/minecraft/class_1320;");
            jmethodID getValue = env->GetMethodID(attrDataClass, "getValue", "()D");
            jmethodID getTypeMethod = getOrElseMethod(env, attrDataClass, "getType", "()Lnet/minecraft/entity/attribute/EntityAttributeModifier$Operation;", "getType", "()Lnet/minecraft/class_1322$class_1323;");

            jobject jsonArray = env->NewObject(jsonArrayClass, jsonArrayConstructor);
            jint size = env->CallIntMethod(attributesData, sizeMethod);

            for (int i = 0; i < size; i++) {
                jobject jsonObject = env->NewObject(jsonObjectClass, jsonObjectConstructor);

                jobject attrData = env->CallObjectMethod(attributesData, getMethod, i);
                jobject attribute = env->CallObjectMethod(attrData, getAttribute);

                jclass attrClass = env->GetObjectClass(attribute);
                jmethodID getTranslationKey = getOrElseMethod(env, attrClass, "getTranslationKey", "()Ljava/lang/String;", "method_27867", "()Ljava/lang/String;");
                jstring translationKey = (jstring)env->CallObjectMethod(attribute, getTranslationKey);

                jobject type = env->CallObjectMethod(attrData, getTypeMethod);
                jclass typeClass = env->GetObjectClass(type);
                jmethodID toStringMethod = env->GetMethodID(typeClass, "toString", "()Ljava/lang/String;");
                jstring stringfyType = (jstring)env->CallObjectMethod(type, toStringMethod);

                jdouble value = env->CallDoubleMethod(attrData, getValue);
                jobject valueObject = env->NewObject(doubleClass, doubleConstructor, value);

                env->CallVoidMethod(jsonObject, addStringMethod, env->NewStringUTF("attributeKey"), translationKey);
                env->CallVoidMethod(jsonObject, addNumberMethod, env->NewStringUTF("value"), valueObject);
                env->CallVoidMethod(jsonObject, addStringMethod, env->NewStringUTF("operation"), stringfyType);

                env->CallVoidMethod(jsonArray, addJsonArray, jsonObject);

                env->DeleteLocalRef(jsonObject);
                env->DeleteLocalRef(attrData);
                env->DeleteLocalRef(attribute);
                env->DeleteLocalRef(attrClass);
                env->DeleteLocalRef(translationKey);
                env->DeleteLocalRef(type);
                env->DeleteLocalRef(typeClass);
                env->DeleteLocalRef(stringfyType);
                env->DeleteLocalRef(valueObject);
            }

            env->CallVoidMethod(itemObject, addMethod, env->NewStringUTF("attributes"), jsonArray);
            env->DeleteLocalRef(jsonArray);
        }
        env->DeleteLocalRef(attributesData);
        env->DeleteLocalRef(attrDataClass);
    }

    { // Saving Effects
        jclass effectDataClass = env->FindClass("ru/nedan/neverbuy/items/data/EffectData");

        jmethodID getEffectsData = env->GetMethodID(itemClass, "getEffects", "()Ljava/util/List;");
        jobject effectsData = env->CallObjectMethod(item, getEffectsData);

        if (!env->CallBooleanMethod(effectsData, isEmptyMethod)) {
            jobject effectsArray = env->NewObject(jsonArrayClass, jsonArrayConstructor);

            jint size = env->CallIntMethod(effectsData, sizeMethod);
            for (int i = 0; i < size; i++) {
                jobject effectObj = env->NewObject(jsonObjectClass, jsonObjectConstructor);

                jobject effectData = env->CallObjectMethod(effectsData, getMethod, i);

                jmethodID getEffect = getOrElseMethod(env, effectDataClass, "getEffectType", "()Lnet/minecraft/entity/effect/StatusEffect;", "getEffectType", "()Lnet/minecraft/class_1291;");
                jmethodID getDuration = env->GetMethodID(effectDataClass, "getDuration", "()I");
                jmethodID getAmplifier = env->GetMethodID(effectDataClass, "getAmplifier", "()I");

                jobject effect = env->CallObjectMethod(effectData, getEffect);

                jclass effectClass = env->GetObjectClass(effect);

                jmethodID getTranslationKey = getOrElseMethod(env, effectClass, "getTranslationKey", "()Ljava/lang/String;", "method_5567", "()Ljava/lang/String;");
                jstring translationKey = (jstring)env->CallObjectMethod(effect, getTranslationKey);

                jint duration = env->CallIntMethod(effectData, getDuration);
                jint amplifier = env->CallIntMethod(effectData, getAmplifier);

                jobject durationObject = env->NewObject(integerClass, integerConstructor, duration);
                jobject amplifierObject = env->NewObject(integerClass, integerConstructor, amplifier);

                env->CallVoidMethod(effectObj, addStringMethod, env->NewStringUTF("effectKey"), translationKey);
                env->CallVoidMethod(effectObj, addNumberMethod, env->NewStringUTF("duration"), durationObject);
                env->CallVoidMethod(effectObj, addNumberMethod, env->NewStringUTF("amplifier"), amplifierObject);

                env->CallVoidMethod(effectsArray, addJsonArray, effectObj);

                env->DeleteLocalRef(effectObj);
                env->DeleteLocalRef(effectData);
                env->DeleteLocalRef(effect);
                env->DeleteLocalRef(effectClass);
                env->DeleteLocalRef(translationKey);
                env->DeleteLocalRef(durationObject);
                env->DeleteLocalRef(amplifierObject);
            }

            env->CallVoidMethod(itemObject, addMethod, env->NewStringUTF("effects"), effectsArray);
            env->DeleteLocalRef(effectsArray);
        }
        env->DeleteLocalRef(effectsData);
    }

    { // SAVING TOOLTIP
        jmethodID getTooltip = env->GetMethodID(itemClass, "getTooltip", "()Ljava/util/List;");
        jobject tooltip = env->CallObjectMethod(item, getTooltip);

        if (!env->CallBooleanMethod(tooltip, isEmptyMethod)) {
            jobject jsonArray = env->NewObject(jsonArrayClass, jsonArrayConstructor);
            jint size = env->CallIntMethod(tooltip, sizeMethod);

            for (int i = 0; i < size; i++) {
                jstring string = (jstring)env->CallObjectMethod(tooltip, getMethod, i);
                env->CallVoidMethod(jsonArray, addStringJsonArray, string);
            }

            env->CallVoidMethod(itemObject, addMethod, env->NewStringUTF("tooltip"), jsonArray);
            env->DeleteLocalRef(jsonArray);
        }

        env->DeleteLocalRef(tooltip);
    }

    { // SAVING ENCHANTMENTS
        jclass enchDataClass = env->FindClass("ru/nedan/neverbuy/items/data/EnchantmentData");

        jmethodID getEnchantmentsData = env->GetMethodID(itemClass, "getEnchantmentsData", "()Ljava/util/List;");
        jobject enchantmentsData = env->CallObjectMethod(item, getEnchantmentsData);

        if (!env->CallBooleanMethod(enchantmentsData, isEmptyMethod)) {
            jobject jsonArray = env->NewObject(jsonArrayClass, jsonArrayConstructor);
            jint size = env->CallIntMethod(enchantmentsData, sizeMethod);

            for (int i = 0; i < size; i++) {
                jobject jsonObject = env->NewObject(jsonObjectClass, jsonObjectConstructor);
                jobject enchData = env->CallObjectMethod(enchantmentsData, getMethod, i);

                jmethodID getLevel = env->GetMethodID(enchDataClass, "getLevel", "()I");
                jint level = env->CallIntMethod(enchData, getLevel);
                jobject levelObject = env->NewObject(integerClass, integerConstructor, level);

                jmethodID getEnchantment = getOrElseMethod(env, enchDataClass, "getEnchantment", "()Lnet/minecraft/enchantment/Enchantment;", "getEnchantment", "()Lnet/minecraft/class_1887;");
                jobject enchantment = env->CallObjectMethod(enchData, getEnchantment);
                jclass enchClass = env->GetObjectClass(enchantment);

                jmethodID getTranslationKey = getOrElseMethod(env, enchClass, "getTranslationKey", "()Ljava/lang/String;", "method_8184", "()Ljava/lang/String;");
                jstring translationKey = (jstring)env->CallObjectMethod(enchantment, getTranslationKey);

                env->CallVoidMethod(jsonObject, addStringMethod, env->NewStringUTF("enchantmentKey"), translationKey);
                env->CallVoidMethod(jsonObject, addNumberMethod, env->NewStringUTF("level"), levelObject);

                env->CallVoidMethod(jsonArray, addJsonArray, jsonObject);

                env->DeleteLocalRef(levelObject);
                env->DeleteLocalRef(translationKey);
                env->DeleteLocalRef(enchantment);
                env->DeleteLocalRef(enchClass);
                env->DeleteLocalRef(jsonObject);
                env->DeleteLocalRef(enchData);
            }

            env->CallVoidMethod(itemObject, addMethod, env->NewStringUTF("enchantments"), jsonArray);
        }
    }

    env->DeleteLocalRef(itemClass);
    env->DeleteLocalRef(jsonObjectClass);
    env->DeleteLocalRef(jsonArrayClass);
    env->DeleteLocalRef(listClass);
    env->DeleteLocalRef(doubleClass);
    env->DeleteLocalRef(integerClass);
}

jstring ItemSerializer::serialize(JNIEnv* env, jobject itemStack) {
    jclass nbtClass = env->FindClass("net/minecraft/nbt/NbtCompound");
    if (nbtClass == nullptr) {
        env->ExceptionClear();
        nbtClass = env->FindClass("net/minecraft/class_2487");
    }
    if (nbtClass == nullptr) {
        env->ExceptionDescribe();
        return nullptr;
    }

    jmethodID nbtCtor = env->GetMethodID(nbtClass, "<init>", "()V");
    if (nbtCtor == nullptr) {
        env->ExceptionDescribe();
        return nullptr;
    }
    jobject nbtObject = env->NewObject(nbtClass, nbtCtor);

    jclass itemStackClass = env->GetObjectClass(itemStack);
    jmethodID writeNbt = env->GetMethodID(itemStackClass, "writeNbt", "(Lnet/minecraft/nbt/NbtCompound;)Lnet/minecraft/nbt/NbtCompound;");
    if (writeNbt == nullptr) {
        env->ExceptionClear();
        writeNbt = env->GetMethodID(itemStackClass, "method_7981", "(Lnet/minecraft/class_2487;)Lnet/minecraft/class_2487;");
    }
    if (writeNbt == nullptr) {
        env->ExceptionDescribe();
        return nullptr;
    }

    env->CallObjectMethod(itemStack, writeNbt, nbtObject);

    jmethodID toStringMethod = env->GetMethodID(nbtClass, "toString", "()Ljava/lang/String;");
    if (toStringMethod == nullptr) {
        env->ExceptionDescribe();
        return nullptr;
    }

    return (jstring)env->CallObjectMethod(nbtObject, toStringMethod);
}

void ItemSerializer::createFile(JNIEnv* env, jobject file) {
    jclass fileWriterClass = env->FindClass("java/io/FileWriter");
    jmethodID fileWriterCtor = env->GetMethodID(fileWriterClass, "<init>", "(Ljava/io/File;)V");
    jobject fileWriter = env->NewObject(fileWriterClass, fileWriterCtor, file);

    jclass jsonObjectClass = env->FindClass("com/google/gson/JsonObject");
    jmethodID jsonObjectCtor = env->GetMethodID(jsonObjectClass, "<init>", "()V");

    jobject main = env->NewObject(jsonObjectClass, jsonObjectCtor);
    jobject settingsObject = env->NewObject(jsonObjectClass, jsonObjectCtor);
    jobject itemsObject = env->NewObject(jsonObjectClass, jsonObjectCtor);

    jmethodID addMethod = env->GetMethodID(jsonObjectClass, "add", "(Ljava/lang/String;Lcom/google/gson/JsonElement;)V");

    jclass configClass = env->FindClass("ru/nedan/neverbuy/config/Config");
    jfieldID settingsFieldID = env->GetStaticFieldID(configClass, "settings", "Ljava/util/List;");
    jobject settingsList = env->GetStaticObjectField(configClass, settingsFieldID);

    jclass listClass = env->FindClass("java/util/List");
    jmethodID sizeMethod = env->GetMethodID(listClass, "size", "()I");
    jmethodID getMethod = env->GetMethodID(listClass, "get", "(I)Ljava/lang/Object;");

    jint size = env->CallIntMethod(settingsList, sizeMethod);

    jclass settingClass = env->FindClass("ru/nedan/neverbuy/config/Setting");
    jmethodID getValueMethod = env->GetMethodID(settingClass, "getValue", "()Ljava/lang/Object;");
    jmethodID getNameMethod = env->GetMethodID(settingClass, "getName", "()Ljava/lang/String;");

    jmethodID addPropertyStringMethod = env->GetMethodID(jsonObjectClass, "addProperty", "(Ljava/lang/String;Ljava/lang/String;)V");
    jmethodID addPropertyBooleanMethod = env->GetMethodID(jsonObjectClass, "addProperty", "(Ljava/lang/String;Ljava/lang/Boolean;)V");
    jmethodID addPropertyNumberMethod = env->GetMethodID(jsonObjectClass, "addProperty", "(Ljava/lang/String;Ljava/lang/Number;)V");

    jclass numberClass = env->FindClass("java/lang/Number");
    jclass booleanClass = env->FindClass("java/lang/Boolean");
    jmethodID booleanValueOfMethod = env->GetStaticMethodID(booleanClass, "valueOf", "(Z)Ljava/lang/Boolean;");

    for (int i = 0; i < size; i++) {
        jobject setting = env->CallObjectMethod(settingsList, getMethod, i);
        jobject value = env->CallObjectMethod(setting, getValueMethod);
        jstring name = (jstring)env->CallObjectMethod(setting, getNameMethod);

        jobject valueObject = env->NewObject(jsonObjectClass, jsonObjectCtor);

        if (value == NULL) {
            jstring nullStr = env->NewStringUTF("null");
            env->CallVoidMethod(valueObject, addPropertyStringMethod, env->NewStringUTF("value"), nullStr);
            env->DeleteLocalRef(nullStr);
        }
        else if (env->IsInstanceOf(value, numberClass)) {
            env->CallVoidMethod(valueObject, addPropertyNumberMethod, env->NewStringUTF("value"), value);
        }
        else if (env->IsInstanceOf(value, booleanClass)) {
            jmethodID booleanValueMethod = env->GetMethodID(booleanClass, "booleanValue", "()Z");
            jboolean boolValue = env->CallBooleanMethod(value, booleanValueMethod);
            jobject boolObject = env->CallStaticObjectMethod(booleanClass, booleanValueOfMethod, boolValue);
            env->CallVoidMethod(valueObject, addPropertyBooleanMethod, env->NewStringUTF("value"), boolObject);
            env->DeleteLocalRef(boolObject);
        }
        else {
            jclass objClass = env->GetObjectClass(value);
            jmethodID toStringMethod = env->GetMethodID(objClass, "toString", "()Ljava/lang/String;");
            jstring valueStr = (jstring)env->CallObjectMethod(value, toStringMethod);
            env->CallVoidMethod(valueObject, addPropertyStringMethod, env->NewStringUTF("value"), valueStr);

            env->DeleteLocalRef(objClass);
            env->DeleteLocalRef(valueStr);
        }

        env->CallVoidMethod(settingsObject, addMethod, name, valueObject);

        env->DeleteLocalRef(setting);
        env->DeleteLocalRef(value);
        env->DeleteLocalRef(name);
        env->DeleteLocalRef(valueObject);
    }

    env->CallVoidMethod(main, addMethod, env->NewStringUTF("settings"), settingsObject);
    env->CallVoidMethod(main, addMethod, env->NewStringUTF("items"), itemsObject);

    jclass neverBuyClass = env->FindClass("ru/nedan/neverbuy/NeverBuy");
    jmethodID getInstanceMethod = env->GetStaticMethodID(neverBuyClass, "getInstance", "()Lru/nedan/neverbuy/NeverBuy;");
    jmethodID getAutoBuyMethod = env->GetMethodID(neverBuyClass, "getAutoBuy", "()Lru/nedan/neverbuy/autobuy/AutoBuy;");

    jobject neverBuy = env->CallStaticObjectMethod(neverBuyClass, getInstanceMethod);

    jobject autoBuy = env->CallObjectMethod(neverBuy, getAutoBuyMethod);
    saveItems(env, autoBuy, itemsObject);

    jmethodID toStringMethod = env->GetMethodID(jsonObjectClass, "toString", "()Ljava/lang/String;");
    jmethodID writeMethod = env->GetMethodID(fileWriterClass, "write", "(Ljava/lang/String;)V");

    jstring jsonString = (jstring)env->CallObjectMethod(main, toStringMethod);
    jstring encryptedString = encrypt(env, jsonString);

    env->CallVoidMethod(fileWriter, writeMethod, jsonString);

    jmethodID closeMethod = env->GetMethodID(fileWriterClass, "close", "()V");
    env->CallVoidMethod(fileWriter, closeMethod);

    env->DeleteLocalRef(fileWriter);
    env->DeleteLocalRef(main);
    env->DeleteLocalRef(settingsObject);
    env->DeleteLocalRef(itemsObject);
    env->DeleteLocalRef(settingsList);
    env->DeleteLocalRef(listClass);
    env->DeleteLocalRef(settingClass);
    env->DeleteLocalRef(numberClass);
    env->DeleteLocalRef(booleanClass);
}
