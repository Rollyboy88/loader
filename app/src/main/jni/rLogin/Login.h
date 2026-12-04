#include <jni.h>
#include <string>
#include <android/log.h>
#include <curl/curl.h>
#include "json.hpp"
#include <openssl/md5.h>
#include <cstring>
#include <cstdlib>
#include <ctime>

using json = nlohmann::ordered_json;

// ---------- Global ----------
bool xConnected = false;
bool xServerConnection = false;
bool memek = false;
std::string g_Auth, g_Token;
std::string expiredDate = " ";

// ---------- Memory callback ----------
struct MemoryStruct {
    char *memory;
    size_t size;
};

static size_t WriteMemoryCallback(void *contents, size_t size, size_t nmemb, void *userp) {
    size_t realsize = size * nmemb;
    struct MemoryStruct *mem = (struct MemoryStruct *) userp;
    mem->memory = (char *) realloc(mem->memory, mem->size + realsize + 1);
    if (mem->memory == NULL) return 0;
    memcpy(&(mem->memory[mem->size]), contents, realsize);
    mem->size += realsize;
    mem->memory[mem->size] = 0;
    return realsize;
}

// ---------- MD5 ----------
std::string CalcMD5(const std::string &s) {
    unsigned char hash[MD5_DIGEST_LENGTH];
    MD5((const unsigned char*)s.c_str(), s.length(), hash);
    char tmp[4];
    std::string result;
    for (int i = 0; i < MD5_DIGEST_LENGTH; i++) {
        sprintf(tmp, "%02x", hash[i]);
        result += tmp;
    }
    return result;
}

// ---------- Get Android ID ----------
const char *GetAndroidID(JNIEnv *env, jobject context) {
    jclass contextClass = env->FindClass("android/content/Context");
    jmethodID getContentResolver = env->GetMethodID(contextClass, "getContentResolver", "()Landroid/content/ContentResolver;");
    jclass settingSecure = env->FindClass("android/provider/Settings$Secure");
    jmethodID getString = env->GetStaticMethodID(settingSecure, "getString", "(Landroid/content/ContentResolver;Ljava/lang/String;)Ljava/lang/String;");
    jobject resolver = env->CallObjectMethod(context, getContentResolver);
    jstring id = (jstring) env->CallStaticObjectMethod(settingSecure, getString, resolver, env->NewStringUTF("android_id"));
    return env->GetStringUTFChars(id, 0);
}

const char *GetDeviceModel(JNIEnv *env) {
    jclass build = env->FindClass("android/os/Build");
    jfieldID model = env->GetStaticFieldID(build, "MODEL", "Ljava/lang/String;");
    jstring str = (jstring) env->GetStaticObjectField(build, model);
    return env->GetStringUTFChars(str, 0);
}

const char *GetDeviceBrand(JNIEnv *env) {
    jclass build = env->FindClass("android/os/Build");
    jfieldID brand = env->GetStaticFieldID(build, "BRAND", "Ljava/lang/String;");
    jstring str = (jstring) env->GetStaticObjectField(build, brand);
    return env->GetStringUTFChars(str, 0);
}

const char *GetDeviceUniqueIdentifier(JNIEnv *env, const char *uuid) {
    jclass uuidClass = env->FindClass("java/util/UUID");
    int len = strlen(uuid);
    jbyteArray bytes = env->NewByteArray(len);
    env->SetByteArrayRegion(bytes, 0, len, (jbyte*)uuid);
    jmethodID nameUUIDFromBytes = env->GetStaticMethodID(uuidClass, "nameUUIDFromBytes", "([B)Ljava/util/UUID;");
    jmethodID toString = env->GetMethodID(uuidClass, "toString", "()Ljava/lang/String;");
    jobject obj = env->CallStaticObjectMethod(uuidClass, nameUUIDFromBytes, bytes);
    jstring str = (jstring) env->CallObjectMethod(obj, toString);
    return env->GetStringUTFChars(str, 0);
}
