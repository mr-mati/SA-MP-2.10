#include <jni.h>
#include <string>
#include "main.h"
#include "game/CustomAssetManager.h"

extern void RefreshVFSModFileCache();

#define JNI_EXPORT extern "C" JNIEXPORT __attribute__((visibility("default")))

JNI_EXPORT jboolean JNICALL
Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeRegisterAsset(
        JNIEnv* env,
        jobject /* this */,
        jint modelId,
        jint assetType,
        jstring dffPath,
        jstring txdPath,
        jstring colPath) {

    const char* cDff = env->GetStringUTFChars(dffPath, nullptr);
    const char* cTxd = env->GetStringUTFChars(txdPath, nullptr);
    const char* cCol = colPath != nullptr ? env->GetStringUTFChars(colPath, nullptr) : "";

    bool result = CustomAssetManager::GetInstance().RegisterAsset(
            static_cast<int>(modelId),
            static_cast<AssetType>(assetType),
            std::string(cDff),
            std::string(cTxd),
            std::string(cCol)
    );

    FLog("JNI: RegisterAsset called for ModelID: %d. Result: %d", modelId, result);

    env->ReleaseStringUTFChars(dffPath, cDff);
    env->ReleaseStringUTFChars(txdPath, cTxd);
    if (colPath != nullptr) {
        env->ReleaseStringUTFChars(colPath, cCol);
    }

    return result;
}

JNI_EXPORT jboolean JNICALL
Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeLoadAsset(
        JNIEnv* env,
        jobject /* this */,
        jint modelId) {

    bool result = CustomAssetManager::GetInstance().LoadAsset(static_cast<int>(modelId));
    FLog("JNI: LoadAsset called for ModelID: %d. Result: %d", modelId, result);
    return result;
}

JNI_EXPORT void JNICALL
Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeSpawnMiladTower(
        JNIEnv* env,
        jobject /* this */,
        jfloat x,
        jfloat y,
        jfloat z) {

    FLog("JNI: SpawnMiladTower called at (%.2f, %.2f, %.2f)", x, y, z);
    CustomAssetManager::GetInstance().SpawnMiladTower(x, y, z);
}

JNI_EXPORT jboolean JNICALL
Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeLoadCustomMap(
        JNIEnv* env,
        jobject /* this */,
        jstring idePath,
        jstring iplPath) {

    const char* cIde = env->GetStringUTFChars(idePath, nullptr);
    const char* cIpl = env->GetStringUTFChars(iplPath, nullptr);

    bool result = CustomAssetManager::GetInstance().LoadCustomMap(cIde, cIpl);
    FLog("JNI: LoadCustomMap called. Result: %d", result);

    env->ReleaseStringUTFChars(idePath, cIde);
    env->ReleaseStringUTFChars(iplPath, cIpl);

    return result;
}

JNI_EXPORT void JNICALL
Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeRefreshVFS(
        JNIEnv* env,
        jobject /* this */) {

    FLog("JNI: RefreshVFS called.");
    RefreshVFSModFileCache();
}

static const JNINativeMethod g_assetManagerMethods[] = {
    { (char*)"nativeRegisterAsset", (char*)"(IILjava/lang/String;Ljava/lang/String;Ljava/lang/String;)Z", (void*)Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeRegisterAsset },
    { (char*)"nativeLoadAsset", (char*)"(I)Z", (void*)Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeLoadAsset },
    { (char*)"nativeSpawnMiladTower", (char*)"(FFF)V", (void*)Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeSpawnMiladTower },
    { (char*)"nativeLoadCustomMap", (char*)"(Ljava/lang/String;Ljava/lang/String;)Z", (void*)Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeLoadCustomMap },
    { (char*)"nativeRefreshVFS", (char*)"()V", (void*)Java_xyz_mr_1mati_MegaCity_game_AssetManager_nativeRefreshVFS }
};

extern "C" __attribute__((visibility("default"))) void RegisterAssetManagerJNI(JNIEnv* env) {
    jclass clazz = env->FindClass("xyz/mr_mati/MegaCity/game/AssetManager");
    if (clazz) {
        if (env->RegisterNatives(clazz, g_assetManagerMethods, sizeof(g_assetManagerMethods) / sizeof(JNINativeMethod)) < 0) {
            FLog("JNI: Failed to register AssetManager native methods!");
        } else {
            FLog("JNI: AssetManager native methods registered successfully.");
        }
    } else {
        FLog("JNI: Failed to find class xyz/mr_mati/MegaCity/game/AssetManager");
    }
}
