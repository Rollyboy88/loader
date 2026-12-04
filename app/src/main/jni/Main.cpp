#include <jni.h>
#include <string>
#include <android/log.h>
#include "rLogin/Login.h"

#define LOG_TAG "plugin_manager"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, LOG_TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

#ifndef oxorany
#define oxorany(x) x
#endif

// ---------- Implementation of native_Check ----------
extern "C" JNIEXPORT jstring JNICALL
native_Check(JNIEnv *env, jobject thiz, jobject context, jstring userKey) {
    LOGI("native_Check called");
    const char *key = env->GetStringUTFChars(userKey, 0);
    std::string hwid = key;
    hwid += GetAndroidID(env, context);
    hwid += GetDeviceModel(env);
    hwid += GetDeviceBrand(env);
    std::string UUID = GetDeviceUniqueIdentifier(env, hwid.c_str());

    std::string errMsg;
    CURL *curl = curl_easy_init();
    struct MemoryStruct chunk{};
    chunk.memory = (char*)malloc(1);
    chunk.size = 0;

    if (curl) {
        const char *url = "https://raj.lvgames.shop/connect";
        curl_easy_setopt(curl, CURLOPT_URL, url);
        curl_easy_setopt(curl, CURLOPT_POST, 1);
        curl_easy_setopt(curl, CURLOPT_FOLLOWLOCATION, 1);
        curl_easy_setopt(curl, CURLOPT_SSL_VERIFYPEER, 0);
        curl_easy_setopt(curl, CURLOPT_SSL_VERIFYHOST, 0);
        curl_easy_setopt(curl, CURLOPT_USERAGENT, "AbsoluteX/2.0");

        struct curl_slist *headers = NULL;
        headers = curl_slist_append(headers, "Accept: application/json");
        headers = curl_slist_append(headers, "Content-Type: application/x-www-form-urlencoded");
        headers = curl_slist_append(headers, "Charset: UTF-8");
        curl_easy_setopt(curl, CURLOPT_HTTPHEADER, headers);

        char data[1024];
        sprintf(data, "game=PUBG&user_key=%s&serial=%s", key, UUID.c_str());
        curl_easy_setopt(curl, CURLOPT_POSTFIELDS, data);

        curl_easy_setopt(curl, CURLOPT_WRITEFUNCTION, WriteMemoryCallback);
        curl_easy_setopt(curl, CURLOPT_WRITEDATA, (void*)&chunk);

        CURLcode res = curl_easy_perform(curl);
        if (res == CURLE_OK) {
            try {
                json result = json::parse(chunk.memory);
                if (result["status"] == true) {
                    expiredDate = result["data"]["EXP"].get<std::string>();
                    std::string token = result["data"]["token"].get<std::string>();
                    time_t rng = result["data"]["rng"].get<time_t>();
                    if (rng + 30 > time(0)) {
                        std::string auth = "PUBG-";
                        auth += key;
                        auth += "-";
                        auth += UUID;
                        auth += "-Vm8Lk7Uj2JmsjCPVPVjrLa7zgfx3uz9E";
                        std::string outputAuth = CalcMD5(auth);
                        g_Token = token;
                        g_Auth = outputAuth;
                        xConnected = (g_Token == g_Auth);
                        xServerConnection = true;
                        memek = true;
                    }
                } else {
                    errMsg = result["reason"].get<std::string>();
                }
            } catch (json::exception &e) {
                errMsg = e.what();
            }
        } else {
            errMsg = curl_easy_strerror(res);
        }
        curl_easy_cleanup(curl);
        free(chunk.memory);
    }

    env->ReleaseStringUTFChars(userKey, key);
    if (xConnected) {
        return env->NewStringUTF("OK");
    } else {
        return env->NewStringUTF(errMsg.c_str());
    }
}

// ---------- native_GetLastExpiry ----------
extern "C" JNIEXPORT jstring JNICALL
native_GetLastExpiry(JNIEnv *env, jobject thiz) {
    LOGI("native_GetLastExpiry called, expiry=%s", expiredDate.c_str());
    return env->NewStringUTF(expiredDate.c_str());
}

// ---------- ziplink ----------
extern "C" JNIEXPORT jstring JNICALL
Java_com_pubg_activity_LoginActivity_ziplink(JNIEnv *env, jobject thiz) {
    return env->NewStringUTF(oxorany("https://github.com/sufi8892/sufi/releases/download/Sufi/reisock.zip"));
}

// ---------- BoxApp ----------
extern "C" JNIEXPORT jstring JNICALL
Java_com_pubg_ViralCheatApp_BoxApp(JNIEnv *env, jobject thiz) {
    return env->NewStringUTF(oxorany("2160H-OWNERBGMICHEAT"));
}

// ---------- Registration Functions ----------
int Register1(JNIEnv *env) {
    const char *className = "com/pubg/activity/LoginActivity";
    jclass clazz = env->FindClass(className);
    if (clazz == NULL) {
        LOGE("Register1: FindClass failed for %s", className);
        if (env->ExceptionCheck()) {
            env->ExceptionDescribe();
            env->ExceptionClear();
        }
        return -1;
    }
    JNINativeMethod methods[1];
    methods[0].name = "native_Check";
    methods[0].signature = "(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;";
    methods[0].fnPtr = (void *) native_Check;

    if (env->RegisterNatives(clazz, methods, 1) != 0) {
        LOGE("Register1: RegisterNatives failed for native_Check");
        if (env->ExceptionCheck()) {
            env->ExceptionDescribe();
            env->ExceptionClear();
        }
        return -1;
    }
    LOGI("Register1: native_Check registered successfully");
    return 0;
}

int Register2(JNIEnv *env) {
    const char *className = "com/pubg/activity/LoginActivity";
    jclass clazz = env->FindClass(className);
    if (clazz == NULL) {
        LOGE("Register2: FindClass failed for %s", className);
        if (env->ExceptionCheck()) {
            env->ExceptionDescribe();
            env->ExceptionClear();
        }
        return -1;
    }
    JNINativeMethod methods[1];
    methods[0].name = "native_GetLastExpiry";
    methods[0].signature = "()Ljava/lang/String;";
    methods[0].fnPtr = (void *) native_GetLastExpiry;

    if (env->RegisterNatives(clazz, methods, 1) != 0) {
        LOGE("Register2: RegisterNatives failed for native_GetLastExpiry");
        if (env->ExceptionCheck()) {
            env->ExceptionDescribe();
            env->ExceptionClear();
        }
        return -1;
    }
    LOGI("Register2: native_GetLastExpiry registered successfully");
    return 0;
}

// ---------- JNI_OnLoad (with registration) ----------
JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *vm, void *reserved) {
    LOGI("JNI_OnLoad called");
    JNIEnv *env;
    if (vm->GetEnv((void **) &env, JNI_VERSION_1_6) != JNI_OK) {
        LOGE("JNI_OnLoad: GetEnv failed");
        return -1;
    }

    // Clear pending exceptions
    if (env->ExceptionCheck()) {
        LOGE("JNI_OnLoad: Pending exception cleared");
        env->ExceptionDescribe();
        env->ExceptionClear();
    }

    if (Register1(env) != 0) {
        LOGE("JNI_OnLoad: Register1 failed");
        return -1;
    }
    if (Register2(env) != 0) {
        LOGE("JNI_OnLoad: Register2 failed");
        return -1;
    }

    LOGI("JNI_OnLoad: Success");
    return JNI_VERSION_1_6;
}