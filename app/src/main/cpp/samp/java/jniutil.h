#pragma once

#include "main.h"

#define EXCEPTION_CHECK(env) \
	if ((env)->ExceptionCheck()) \ 
	{ \
		(env)->ExceptionDescribe(); \
		(env)->ExceptionClear(); \
		return; \
	}

inline JNIEnv* getJNIEnv()
{
    if (!javaVM) return nullptr;
    JNIEnv* env = nullptr;
    jint res = javaVM->GetEnv((void**)&env, JNI_VERSION_1_6);
    if (res == JNI_EDETACHED) {
        if (javaVM->AttachCurrentThread(&env, nullptr) != JNI_OK) {
            return nullptr;
        }
    }
    return env;
}

class CJavaWrapper
{
public:
    CJavaWrapper(JNIEnv *env, jobject activity);
    ~CJavaWrapper() {
        JNIEnv* p = getJNIEnv();
        if (p) {
            if (activity) p->DeleteGlobalRef(activity);
            if (sampClass) p->DeleteGlobalRef(sampClass);
        }
    };
    
    const char* GetClipboardString();
    void SetPauseState(bool pause);
    void ShowLoadingScreen();
    void HideLoadingScreen();
    void ShowTab();
    void HideTab();
    void ShowMap();
    void HideMap();
    void SetTab(int id, char* names, int score, int pings);
    void ClearTab();
    
    void ShowKeyboard();
    void HideKeyboard();

	void exitGame();

    jbyteArray as_byte_array(unsigned char* buf, int len) {
        JNIEnv* p = getJNIEnv();
        if (!p) return nullptr;
		jbyteArray array = p->NewByteArray (len);
		p->SetByteArrayRegion (array, 0, len, reinterpret_cast<jbyte*>(buf));
		return array;
	}

    void ShowDialog(int dialogStyle, int dialogID, char* title, char* text, char* button1, char* button2);

	void ShowEditObject();
	void HideEditObject();

    void AddChatMessage(const char* nick, const char* message);
    void SetNearVehicle(bool nearVehicle);
    void SetInVehicle(bool inVehicle);
    void UpdatePlayerStats(float health, float maxHealth, float armour, float breath, int money, int weaponId, int ammo, int inClip, bool isHudVisible, float posX, float posY);

    void PlayUrlStream(const char* szUrl);
    void StopUrlStream();
    void SetUrlStreamVolume(float fVol);

    jobject activity;
    jclass sampClass;
    jmethodID s_setPauseState;
    jmethodID s_showLoadingScreen;
    jmethodID s_hideLoadingScreen;
    jmethodID s_ShowDialog;
    jmethodID s_showTab;
    jmethodID s_showMap;
    jmethodID s_hideMap;
    jmethodID s_setTab;
    jmethodID s_clearTab;
    jmethodID s_hideTab;
    jmethodID s_showInputLayout;
    jmethodID s_hideInputLayout;
	jmethodID s_exitGame;
	jmethodID s_showEditObject;
	jmethodID s_hideEditObject;
    jmethodID s_addChatMessage;
    jmethodID s_setNearVehicle;
    jmethodID s_setInVehicle;
    jmethodID s_updatePlayerStats;
    jmethodID s_playUrlStream;
    jmethodID s_stopUrlStream;
    jmethodID s_setUrlStreamVolume;
};