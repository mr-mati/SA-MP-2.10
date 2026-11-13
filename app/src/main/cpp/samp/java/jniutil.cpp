#include "jniutil.h"
#include "game/game.h"
extern CGame *pGame;

CJavaWrapper::CJavaWrapper(JNIEnv *env, jobject activity)
{
    this->activity = env->NewGlobalRef(activity);

    jclass clas = env->GetObjectClass(activity);
    if(!clas)
    {
        FLog("no clas");
        return;
    }

    s_showTab = env->GetMethodID(clas, "showTab", "()V");
    s_hideTab = env->GetMethodID(clas, "hideTab", "()V");
    s_showMap = env->GetMethodID(clas, "showMap", "()V");
    s_hideMap = env->GetMethodID(clas, "hideMap", "()V");
    s_clearTab = env->GetMethodID(clas, "clearTab", "()V");
    s_setTab = env->GetMethodID(clas, "setTab", "(ILjava/lang/String;II)V");

    s_showLoadingScreen = env->GetMethodID(clas, "showLoadingScreen", "()V");
    s_hideLoadingScreen = env->GetMethodID(clas, "hideLoadingScreen", "()V");

    s_setPauseState = env->GetMethodID(clas, "setPauseState", "(Z)V");
    
    s_ShowDialog = env->GetMethodID(clas, "showDialog", "(II[B[B[B[B)V");

	s_showInputLayout = env->GetMethodID(clas, "showKeyboard", "()V");
    s_hideInputLayout = env->GetMethodID(clas, "hideKeyboard", "()V");

    s_exitGame = env->GetMethodID(clas, "exitGame", "()V");

    s_showEditObject = env->GetMethodID(clas, "showEditObject", "()V");
    s_hideEditObject = env->GetMethodID(clas, "hideEditObject", "()V");

    s_addChatMessage = env->GetMethodID(clas, "addChatMessage", "(Ljava/lang/String;Ljava/lang/String;)V");
    s_setNearVehicle = env->GetMethodID(clas, "setNearVehicle", "(Z)V");
    s_setInVehicle = env->GetMethodID(clas, "setInVehicle", "(Z)V");
    s_updatePlayerStats = env->GetMethodID(clas, "updatePlayerStats", "(FFFFIIIIZFF)V");

    jclass sampCls = env->FindClass("xyz/mr_mati/MegaCity/game/SAMP");
    if (sampCls) {
        s_playUrlStream = env->GetStaticMethodID(sampCls, "playUrlStream", "(Ljava/lang/String;)V");
        s_stopUrlStream = env->GetStaticMethodID(sampCls, "stopUrlStream", "()V");
        s_setUrlStreamVolume = env->GetStaticMethodID(sampCls, "setUrlStreamVolume", "(F)V");
        env->DeleteLocalRef(sampCls);
    }

    env->DeleteLocalRef(clas);
}

void CJavaWrapper::ShowKeyboard()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_showInputLayout) return;
    p->CallVoidMethod(activity, s_showInputLayout);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::HideKeyboard()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_hideInputLayout) return;
    p->CallVoidMethod(activity, s_hideInputLayout);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::ShowLoadingScreen()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_showLoadingScreen) return;
    p->CallVoidMethod(activity, s_showLoadingScreen);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::HideLoadingScreen()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_hideLoadingScreen) return;
    p->CallVoidMethod(activity, s_hideLoadingScreen);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::SetPauseState(bool pause)
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_setPauseState) return;
    p->CallVoidMethod(activity, s_setPauseState, pause);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::SetTab(int id, char* names, int score, int pings)
{
    JNIEnv* global_env = getJNIEnv();

	if (!global_env || !activity || !s_setTab || !names)
	{
		LOGI("No env");
		return;
	}

	jclass strClass = global_env->FindClass("java/lang/String"); 
	if (!strClass) return;
	jmethodID ctorID = global_env->GetMethodID(strClass, "<init>", "([BLjava/lang/String;)V");
	jstring encoding = global_env->NewStringUTF("UTF-8"); 

	jbyteArray bytes = global_env->NewByteArray(strlen(names)); 
	global_env->SetByteArrayRegion(bytes, 0, strlen(names), (jbyte*)names); 
	jstring str1 = (jstring)global_env->NewObject(strClass, ctorID, bytes, encoding);

    global_env->CallVoidMethod(activity, s_setTab, id, str1, score, pings);

    if (strClass) global_env->DeleteLocalRef(strClass);
    if (encoding) global_env->DeleteLocalRef(encoding);
    if (bytes) global_env->DeleteLocalRef(bytes);
    if (str1) global_env->DeleteLocalRef(str1);

    EXCEPTION_CHECK(global_env);
}

void CJavaWrapper::ShowTab()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_showTab) return;
    p->CallVoidMethod(activity, s_showTab);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::HideTab()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_hideTab) return;
    p->CallVoidMethod(activity, s_hideTab);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::ShowMap()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_showMap) return;
    p->CallVoidMethod(activity, s_showMap);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::HideMap()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_hideMap) return;
    p->CallVoidMethod(activity, s_hideMap);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::ClearTab()
{
    JNIEnv* p = getJNIEnv();
    if (!p || !activity || !s_clearTab) return;
    p->CallVoidMethod(activity, s_clearTab);
    EXCEPTION_CHECK(p);
}

void CJavaWrapper::ShowDialog(int dialogStyle, int dialogID, char* title, char* text, char* button1, char* button2)
{
	JNIEnv* env = getJNIEnv();

	if (!env || !activity || !s_ShowDialog)
	{
		FLog("No env");
		return;
	}

	std::string sTitle(title ? title : "");
	std::string sText(text ? text : "");
	std::string sButton1(button1 ? button1 : "");
	std::string sButton2(button2 ? button2 : "");

	jbyteArray jstrTitle = as_byte_array((unsigned char*)sTitle.c_str(), sTitle.length());
	jbyteArray jstrText = as_byte_array((unsigned char*)sText.c_str(), sText.length());
	jbyteArray jstrButton1 = as_byte_array((unsigned char*)sButton1.c_str(), sButton1.length());
	jbyteArray jstrButton2 = as_byte_array((unsigned char*)sButton2.c_str(), sButton2.length());

	env->CallVoidMethod(activity, s_ShowDialog, dialogID, dialogStyle, jstrTitle, jstrText, jstrButton1, jstrButton2);

	if (jstrTitle) env->DeleteLocalRef(jstrTitle);
	if (jstrText) env->DeleteLocalRef(jstrText);
	if (jstrButton1) env->DeleteLocalRef(jstrButton1);
	if (jstrButton2) env->DeleteLocalRef(jstrButton2);

	EXCEPTION_CHECK(env);
}

void CJavaWrapper::exitGame() {

    JNIEnv* env = getJNIEnv();

    if (!env || !activity || !s_exitGame)
    {
        FLog("No env");
        return;
    }

    env->CallVoidMethod(this->activity, this->s_exitGame);
}

void CJavaWrapper::ShowEditObject() {

    JNIEnv* env = getJNIEnv();

    if (!env || !activity || !s_showEditObject)
    {
        FLog("No env");
        return;
    }

    env->CallVoidMethod(this->activity, this->s_showEditObject);
}

void CJavaWrapper::HideEditObject() {

    JNIEnv* env = getJNIEnv();

    if (!env || !activity || !s_hideEditObject)
    {
        FLog("No env");
        return;
    }

    env->CallVoidMethod(this->activity, this->s_hideEditObject);
}

void CJavaWrapper::AddChatMessage(const char* nick, const char* message)
{
    JNIEnv* env = getJNIEnv();
    if (!env || !activity || !s_addChatMessage) return;

    jstring jNick = (nick && strlen(nick) > 0) ? env->NewStringUTF(nick) : env->NewStringUTF("");
    jstring jMsg = (message && strlen(message) > 0) ? env->NewStringUTF(message) : env->NewStringUTF("");

    env->CallVoidMethod(activity, s_addChatMessage, jNick, jMsg);

    if (jNick) env->DeleteLocalRef(jNick);
    if (jMsg) env->DeleteLocalRef(jMsg);

    EXCEPTION_CHECK(env);
}

void CJavaWrapper::SetNearVehicle(bool nearVehicle)
{
    JNIEnv* env = getJNIEnv();
    if (!env || !activity || !s_setNearVehicle) return;

    env->CallVoidMethod(activity, s_setNearVehicle, nearVehicle);

    EXCEPTION_CHECK(env);
}

void CJavaWrapper::SetInVehicle(bool inVehicle)
{
    JNIEnv* env = getJNIEnv();
    if (!env || !activity || !s_setInVehicle) return;

    env->CallVoidMethod(activity, s_setInVehicle, inVehicle);

    EXCEPTION_CHECK(env);
}

void CJavaWrapper::UpdatePlayerStats(float health, float maxHealth, float armour, float breath, int money, int weaponId, int ammo, int inClip, bool isHudVisible, float posX, float posY)
{
    JNIEnv* env = getJNIEnv();
    if (!env || !activity || !s_updatePlayerStats) return;

    env->CallVoidMethod(activity, s_updatePlayerStats, health, maxHealth, armour, breath, money, weaponId, ammo, inClip, (jboolean)isHudVisible, posX, posY);

    EXCEPTION_CHECK(env);
}

void CJavaWrapper::PlayUrlStream(const char* szUrl)
{
    JNIEnv* env = getJNIEnv();
    if (!env || !s_playUrlStream || !szUrl) return;

    jstring jUrl = env->NewStringUTF(szUrl);
    jclass sampCls = env->FindClass("xyz/mr_mati/MegaCity/game/SAMP");
    if (sampCls) {
        env->CallStaticVoidMethod(sampCls, s_playUrlStream, jUrl);
        env->DeleteLocalRef(sampCls);
    }
    if (jUrl) env->DeleteLocalRef(jUrl);

    EXCEPTION_CHECK(env);
}

void CJavaWrapper::StopUrlStream()
{
    JNIEnv* env = getJNIEnv();
    if (!env || !s_stopUrlStream) return;

    jclass sampCls = env->FindClass("xyz/mr_mati/MegaCity/game/SAMP");
    if (sampCls) {
        env->CallStaticVoidMethod(sampCls, s_stopUrlStream);
        env->DeleteLocalRef(sampCls);
    }

    EXCEPTION_CHECK(env);
}

void CJavaWrapper::SetUrlStreamVolume(float fVol)
{
    JNIEnv* env = getJNIEnv();
    if (!env || !s_setUrlStreamVolume) return;

    jclass sampCls = env->FindClass("xyz/mr_mati/MegaCity/game/SAMP");
    if (sampCls) {
        env->CallStaticVoidMethod(sampCls, s_setUrlStreamVolume, (jfloat)fVol);
        env->DeleteLocalRef(sampCls);
    }

    EXCEPTION_CHECK(env);
}