#include <jni.h>
#include <pthread.h>
#include <syscall.h>

#include "main.h"
#include "game/game.h"
#include "game/pad.h"
#include "game/Camera.h"
#include "net/netgame.h"
#include "gui/gui.h"
#include "playertags.h"
#include "audiostream.h"
#include "java/jniutil.h"
#include <dlfcn.h>
#include "StackTrace.h"
#include "SafePointer.h"

// voice
#include "voice_new/Plugin.h"
#include "voice_new/Record.h"
#include "voice_new/Network.h"

#include "vendor/armhook/patch.h"
#include "vendor/str_obfuscator/str_obfuscator.hpp"

#include "settings.h"
#include "game/GPS.h"

#include "crashlytics.h"

/*
Peerapol Unarak
*/

JavaVM* javaVM;

char* g_pszStorage = nullptr;

UI* pUI = nullptr;
CGame *pGame = nullptr;

CNetGame *pNetGame = nullptr;
CPlayerTags* pPlayerTags = nullptr;
CSnapShotHelper* pSnapShotHelper = nullptr;
CAudioStream* pAudioStream = nullptr;
CJavaWrapper* pJavaWrapper = nullptr;
CSettings* pSettings = nullptr;
//CVoice* pVoice = nullptr;

MaterialTextGenerator* pMaterialTextGenerator = nullptr;

bool bDebug = false;
bool bGameInited = false;
bool bNetworkInited = false;
bool g_bCustomHudEnabled = true;

uintptr_t g_libGTASA = 0x00;
uintptr_t g_libSAMP = 0x00;

void ApplyGlobalPatches();
void ApplyPatches_level0();
void ApplyMultiTouchPatches();
void InstallGlobalHooks();
void InstallSpecialHooks();
void InitRenderWareFunctions();
void FLog(const char* fmt, ...);
//void MyLog(const char* fmt, ...);

int work = 0;

void ReadSettingFile()
{
	/*char path[255] = { 0 };
	//sprintf(path, "%ssamp.set", g_pszStorage);
	sprintf(path, "%sNickName.ini", g_pszStorage);

	FILE* fp = fopen(path, "r");
	if (fp == NULL) return;

	char buf[1024];

	// nickname
	if (fgets(buf, 1024, fp) != NULL) {
		buf[strcspn(buf, "\n\r")] = 0;
		strcpy(g_nick, buf);
	}

	fclose(fp);*/

	pSettings = new CSettings();

	firebase::crashlytics::SetUserId(pSettings->Get().szNickName);
}

int hashing(const char* str) {
	int hashing = 5381;
	int c;
	while (c = *str++) {
		hashing = ((hashing << 5) + hashing) + c; /* hash * 33 + c */
		if (hashing < 0) hashing = 100;
	}
	if (hashing < 0) hashing = 100;
	return hashing;
}

void DoDebugLoop()
{
	// ...
}

void DoDebugStuff()
{
	// ...

	RwMatrix mat = pGame->FindPlayerPed()->m_pPed->GetMatrix().ToRwMatrix();
	
	for (int i = 0; i < 100; i++)
	{
		CPlayerPed* ped = pGame->NewPlayer(i, mat.pos.x + i, mat.pos.y, mat.pos.z, 0.0f, false, false);
		//ped->SetCollisionChecking(false);
		//ped->SetGravityProcessing(false);
	}
}
struct sigaction act_old;
struct sigaction act1_old;
struct sigaction act2_old;
struct sigaction act3_old;

thread_local bool g_bCatchSignal = false;
thread_local sigjmp_buf g_SignalJumpBuf;

extern int g_iLastProcessedSkinCollision, g_iLastProcessedEntityCollision, g_iLastRenderedObject;
extern uintptr_t g_dwLastRetAddrCrash;

void WriteNativeCrashReport(const char* sigName, void* faultAddr)
{
	if (!g_pszStorage) return;
	char filePath[512];
	snprintf(filePath, sizeof(filePath), "%s/last_crash.json", g_pszStorage);

	FILE* f = fopen(filePath, "w");
	if (!f) return;

	time_t now = time(nullptr);
	struct tm* tm_info = localtime(&now);
	char timeBuf[64];
	if (tm_info)
		strftime(timeBuf, sizeof(timeBuf), "%Y-%m-%d %H:%M:%S", tm_info);
	else
		snprintf(timeBuf, sizeof(timeBuf), "Unknown Time");

	fprintf(f, "{\n");
	fprintf(f, "  \"crash_type\": \"Native Signal [%s | Fault address: %p]\",\n", sigName, faultAddr);
	fprintf(f, "  \"timestamp\": \"%s\",\n", timeBuf);
	fprintf(f, "  \"stacktrace\": \"Native crash caught by signal handler [%s]. Check samp_log.txt for full backtrace.\",\n", sigName);
	fprintf(f, "  \"device_info\": \"Native C++ Engine\",\n");
	fprintf(f, "  \"app_version\": \"1.0.0\"\n");
	fprintf(f, "}\n");
	fclose(f);
}

void handler(int signum, siginfo_t *info, void* contextPtr)
{
	if (g_bCatchSignal)
	{
		g_bCatchSignal = false;
		FLog("SIGSEGV caught at address %p in protected block! Skipping crash...", info->si_addr);
		siglongjmp(g_SignalJumpBuf, 1);
		return;
	}

	ucontext* context = (ucontext_t*)contextPtr;

	if(info->si_signo == SIGSEGV)
	{
		FLog("SIGSEGV | Fault address: 0x%x", info->si_addr);
		PRINT_CRASH_STATES(context);
		CStackTrace::printBacktrace();
		WriteNativeCrashReport("SIGSEGV", info->si_addr);
	}

	if (act_old.sa_sigaction)
	{
		act_old.sa_sigaction(signum, info, contextPtr);
	}

	return;
}

void handler1(int signum, siginfo_t *info, void* contextPtr)
{
	if (g_bCatchSignal)
	{
		g_bCatchSignal = false;
		FLog("SIGABRT caught at address %p in protected block! Skipping crash...", info->si_addr);
		siglongjmp(g_SignalJumpBuf, 1);
		return;
	}

	ucontext* context = (ucontext_t*)contextPtr;

	if(info->si_signo == SIGABRT)
	{
		FLog("SIGABRT | Fault address: 0x%x", info->si_addr);
		PRINT_CRASH_STATES(context);
		CStackTrace::printBacktrace();
		WriteNativeCrashReport("SIGABRT", info->si_addr);
	}

	if (act1_old.sa_sigaction)
	{
		act1_old.sa_sigaction(signum, info, contextPtr);
	}

	return;
}

void handler2(int signum, siginfo_t *info, void* contextPtr)
{
	if (g_bCatchSignal)
	{
		g_bCatchSignal = false;
		FLog("SIGFPE caught at address %p in protected block! Skipping crash...", info->si_addr);
		siglongjmp(g_SignalJumpBuf, 1);
		return;
	}

	ucontext* context = (ucontext_t*)contextPtr;

	if(info->si_signo == SIGFPE)
	{
		FLog("SIGFPE | Fault address: 0x%x", info->si_addr);
		PRINT_CRASH_STATES(context);
		CStackTrace::printBacktrace();
		WriteNativeCrashReport("SIGFPE", info->si_addr);
	}

	if (act2_old.sa_sigaction)
	{
		act2_old.sa_sigaction(signum, info, contextPtr);
	}

	return;
}

void handler3(int signum, siginfo_t *info, void* contextPtr)
{
	if (g_bCatchSignal)
	{
		g_bCatchSignal = false;
		FLog("SIGBUS caught at address %p in protected block! Skipping crash...", info->si_addr);
		siglongjmp(g_SignalJumpBuf, 1);
		return;
	}

	ucontext* context = (ucontext_t*)contextPtr;

	if(info->si_signo == SIGBUS)
	{
		FLog("SIGBUS | Fault address: 0x%x", info->si_addr);
		PRINT_CRASH_STATES(context);
		CStackTrace::printBacktrace();
		WriteNativeCrashReport("SIGBUS", info->si_addr);
	}

	if (act3_old.sa_sigaction)
	{
		act3_old.sa_sigaction(signum, info, contextPtr);
	}

	return;
}

void DoInitStuff()
{
	if (bGameInited && bNetworkInited) return;

	FLog("DoInitStuff called (bGameInited=%d, bNetworkInited=%d)", (int)bGameInited, (int)bNetworkInited);

	if (bGameInited == false)
	{
		pPlayerTags = new CPlayerTags();
		pSnapShotHelper = new CSnapShotHelper();
		pMaterialTextGenerator = new MaterialTextGenerator();
		pAudioStream = new CAudioStream();
		pAudioStream->Initialize();

		// pUI->splashscreen()->setVisible(false); // Let the splash screen stay visible during connection
		pUI->chat()->setVisible(true);
		pUI->buttonpanel()->setVisible(false);

		pGame->Initialize();
		pGame->SetMaxStats();
		pGame->ToggleThePassingOfTime(false);

		// voice
		LogVoice("[dbg:samp:load] : module loading...");

		for (const auto& loadCallback : Samp::loadCallbacks) {
			if (loadCallback != nullptr) {
				loadCallback();
			}
		}

		Samp::loadStatus = true;

		LogVoice("[dbg:samp:load] : module loaded");

		if (bDebug)
		{
            CCamera& TheCamera = *reinterpret_cast<CCamera*>(g_libGTASA + (VER_x32 ? 0x00951FA8 : 0xBBA8D0));
            //TheCamera.Restore();
            CCamera::SetBehindPlayer();
			pGame->DisplayHUD(true);
			pGame->EnableClock(false);

			DoDebugStuff();
		}

		bGameInited = true;
	}

	if (!bNetworkInited && !bDebug)
	{
		FLog("Creating CNetGame for %s:%d (nick: %s)", pSettings->Get().szHost, pSettings->Get().iPort, pSettings->Get().szNickName);

		pNetGame = new CNetGame(pSettings->Get().szHost, pSettings->Get().iPort, pSettings->Get().szNickName, pSettings->Get().szPassword);
		bNetworkInited = true;

        FLog("DoInitStuff end");
	}
}

extern "C" {
	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_initializeSAMP(JNIEnv *pEnv, jobject thiz)
	{
		pJavaWrapper = new CJavaWrapper(pEnv, thiz);
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_initializeSAMP(JNIEnv *pEnv, jobject thiz)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_initializeSAMP(pEnv, thiz);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_onInputEnd(JNIEnv *pEnv, jobject thiz, jbyteArray str)
	{
		if(pUI)
		{
			pUI->keyboard()->sendForGB(pEnv, thiz, str);
		}
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_onInputEnd(JNIEnv *pEnv, jobject thiz, jbyteArray str)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_onInputEnd(pEnv, thiz, str);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_reloadSettings(JNIEnv *pEnv, jobject thiz)
	{
		if (pSettings) {
			pSettings->Reload();
		}
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_reloadSettings(JNIEnv *pEnv, jobject thiz)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_reloadSettings(pEnv, thiz);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_setCustomHudEnabled(JNIEnv *pEnv, jobject thiz, jboolean enabled)
	{
		g_bCustomHudEnabled = enabled;
		if (g_libGTASA) {
			if (!enabled) {
				*(uint8_t*)(g_libGTASA + (VER_x32 ? 0x819D88 : 0x9FF3A8)) = 1;
			} else {
				*(uint8_t*)(g_libGTASA + (VER_x32 ? 0x819D88 : 0x9FF3A8)) = 0;
			}
		}
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_setCustomHudEnabled(JNIEnv *pEnv, jobject thiz, jboolean enabled)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_setCustomHudEnabled(pEnv, thiz, enabled);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_setWaypoint(JNIEnv *pEnv, jobject thiz, jfloat x, jfloat y)
	{
		CGPS::SetWaypoint(x, y);
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_setWaypoint(JNIEnv *pEnv, jobject thiz, jfloat x, jfloat y)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_setWaypoint(pEnv, thiz, x, y);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_clearWaypoint(JNIEnv *pEnv, jobject thiz)
	{
		CGPS::ClearWaypoint();
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_clearWaypoint(JNIEnv *pEnv, jobject thiz)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_clearWaypoint(pEnv, thiz);
	}

	JNIEXPORT jfloatArray JNICALL Java_xyz_mr_1mati_samp_game_SAMP_getGpsRoutePoints(JNIEnv *pEnv, jobject thiz)
	{
		std::vector<CVector> route;
		if (CGPS::GetGpsRoutePoints(route) && route.size() >= 2) {
			jsize totalElements = static_cast<jsize>(route.size() * 2);
			jfloatArray resultArray = pEnv->NewFloatArray(totalElements);
			if (resultArray) {
				std::vector<jfloat> rawCoords;
				rawCoords.reserve(totalElements);
				for (const auto& pt : route) {
					rawCoords.push_back(pt.x);
					rawCoords.push_back(pt.y);
				}
				pEnv->SetFloatArrayRegion(resultArray, 0, totalElements, rawCoords.data());
				return resultArray;
			}
		}
		return pEnv->NewFloatArray(0);
	}
	JNIEXPORT jfloatArray JNICALL Java_com_samp_mobile_game_SAMP_getGpsRoutePoints(JNIEnv *pEnv, jobject thiz)
	{
		return Java_xyz_mr_1mati_samp_game_SAMP_getGpsRoutePoints(pEnv, thiz);
	}

	JNIEXPORT jfloat JNICALL Java_xyz_mr_1mati_samp_game_SAMP_getPlayerHeading(JNIEnv *pEnv, jobject thiz)
	{
		return CGPS::GetPlayerHeading();
	}
	JNIEXPORT jfloat JNICALL Java_com_samp_mobile_game_SAMP_getPlayerHeading(JNIEnv *pEnv, jobject thiz)
	{
		return Java_xyz_mr_1mati_samp_game_SAMP_getPlayerHeading(pEnv, thiz);
	}

	JNIEXPORT jfloatArray JNICALL Java_xyz_mr_1mati_samp_game_SAMP_getRoadRoute(JNIEnv *pEnv, jobject thiz, jfloat startX, jfloat startY, jfloat targetX, jfloat targetY)
	{
		std::vector<CVector> route;
		if (CGPS::CalculatePath(startX, startY, targetX, targetY, route) && route.size() >= 2) {
			jsize totalElements = static_cast<jsize>(route.size() * 2);
			jfloatArray resultArray = pEnv->NewFloatArray(totalElements);
			if (resultArray) {
				std::vector<jfloat> rawCoords;
				rawCoords.reserve(totalElements);
				for (const auto& pt : route) {
					rawCoords.push_back(pt.x);
					rawCoords.push_back(pt.y);
				}
				pEnv->SetFloatArrayRegion(resultArray, 0, totalElements, rawCoords.data());
				return resultArray;
			}
		}
		return pEnv->NewFloatArray(0);
	}

	JNIEXPORT jfloatArray JNICALL Java_com_samp_mobile_game_SAMP_getRoadRoute(JNIEnv *pEnv, jobject thiz, jfloat startX, jfloat startY, jfloat targetX, jfloat targetY)
	{
		return Java_xyz_mr_1mati_samp_game_SAMP_getRoadRoute(pEnv, thiz, startX, startY, targetX, targetY);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_onEventBackPressed(JNIEnv *pEnv, jobject thiz)
	{
		if(pSettings)
		{
			if(pSettings->Get().iAndroidKeyboard)
				pJavaWrapper->HideKeyboard();
		}
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_onEventBackPressed(JNIEnv *pEnv, jobject thiz)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_onEventBackPressed(pEnv, thiz);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_ui_dialog_DialogManager_sendDialogResponse(JNIEnv* pEnv, jobject thiz, jint i3, jint i, jint i2, jbyteArray str)
	{
		jboolean isCopy = true;

		jbyte* pMsg = pEnv->GetByteArrayElements(str, &isCopy);
		jsize length = pEnv->GetArrayLength(str);

		std::string szStr((char*)pMsg, length);
		
		if(pNetGame) {
			pNetGame->SendDialogResponse(i, i3, i2, (char*)szStr.c_str());
		}

		pEnv->ReleaseByteArrayElements(str, pMsg, JNI_ABORT);
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_ui_dialog_DialogManager_sendDialogResponse(JNIEnv* pEnv, jobject thiz, jint i3, jint i, jint i2, jbyteArray str)
	{
		Java_xyz_mr_1mati_samp_game_ui_dialog_DialogManager_sendDialogResponse(pEnv, thiz, i3, i, i2, str);
	}

	extern bool bNeedEnterVehicle;

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_sendKeyPress(JNIEnv *pEnv, jobject thiz, jint keyId)
	{
		switch (keyId) {
			case 0: // TAB
				if (pUI) pUI->playertablist()->show();
				break;
			case 1: // ESC
				if (pNetGame && pNetGame->GetTextDrawPool()) {
					pNetGame->GetTextDrawPool()->SetSelectState(false, 0);
				}
				break;
			case 2: // ALT
				LocalPlayerKeys.bKeys[ePadKeys::KEY_WALK] = true;
				break;
			case 3: // H
				LocalPlayerKeys.bKeys[ePadKeys::KEY_CTRL_BACK] = true;
				break;
			case 4: // F
				LocalPlayerKeys.bKeys[ePadKeys::KEY_SECONDARY_ATTACK] = true;
				break;
			case 5: // Y
				LocalPlayerKeys.bKeys[ePadKeys::KEY_YES] = true;
				break;
			case 6: // N
				LocalPlayerKeys.bKeys[ePadKeys::KEY_NO] = true;
				break;
			case 7: // G / Passenger
				bNeedEnterVehicle = true;
				break;
			case 8: // 2
				LocalPlayerKeys.bKeys[ePadKeys::KEY_SUBMISSION] = true;
				break;
			case 10: // Camera Toggle
				{
					CCamera& TheCamera = *reinterpret_cast<CCamera*>(g_libGTASA + (VER_x32 ? 0x00951FA8 : 0xBBA8D0));
					if (pGame && pGame->FindPlayerPed()) {
						if (pGame->FindPlayerPed()->IsInVehicle()) {
							TheCamera.m_nCarZoom = (TheCamera.m_nCarZoom + 1) % 4;
						} else {
							TheCamera.m_nPedZoom = (TheCamera.m_nPedZoom + 1) % 4;
						}
					}
				}
				break;
			default:
				break;
		}
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_sendKeyPress(JNIEnv *pEnv, jobject thiz, jint keyId)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_sendKeyPress(pEnv, thiz, keyId);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_sendPassengerEnter(JNIEnv *pEnv, jobject thiz)
	{
		bNeedEnterVehicle = true;
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_sendPassengerEnter(JNIEnv *pEnv, jobject thiz)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_sendPassengerEnter(pEnv, thiz);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_setVoiceRecording(JNIEnv *pEnv, jobject thiz, jboolean active)
	{
		if (pUI && pUI->voicebutton()) {
			pUI->voicebutton()->setRecording(active == JNI_TRUE);
		}
		Plugin::SetVoiceRecording(active == JNI_TRUE);
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_setVoiceRecording(JNIEnv *pEnv, jobject thiz, jboolean active)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_setVoiceRecording(pEnv, thiz, active);
	}

	JNIEXPORT void JNICALL Java_xyz_mr_1mati_samp_game_SAMP_cycleNextWeapon(JNIEnv *pEnv, jobject thiz)
	{
		if (pNetGame && pNetGame->GetPlayerPool() && pNetGame->GetPlayerPool()->GetLocalPlayer()) {
			CPlayerPed* pLocalPed = pNetGame->GetPlayerPool()->GetLocalPlayer()->GetPlayerPed();
			if (pLocalPed && pLocalPed->m_pPed) {
				pLocalPed->CycleNextWeapon();
			}
		}
	}
	JNIEXPORT void JNICALL Java_com_samp_mobile_game_SAMP_cycleNextWeapon(JNIEnv *pEnv, jobject thiz)
	{
		Java_xyz_mr_1mati_samp_game_SAMP_cycleNextWeapon(pEnv, thiz);
	}
}

void MainLoop()
{
	if (pGame->bIsGameExiting) return;

	DoInitStuff();

	if (bDebug) {
		DoDebugLoop();
	}

	if (pNetGame) {
		pNetGame->Process();

		if (pNetGame->GetGameState() == GAMESTATE_CONNECTED) {
			static bool bConnectedHideOnce = false;
			if (!bConnectedHideOnce) {
				bConnectedHideOnce = true;
				if (pJavaWrapper) pJavaWrapper->HideLoadingScreen();
			}
		}

		if (g_libGTASA) {
			uint8_t* pMenuActive = (uint8_t*)(g_libGTASA + (VER_x32 ? 0x8D85B8 : 0xB78B88));
			if (*pMenuActive != 0) {
				*pMenuActive = 0;
				if (pJavaWrapper) {
					pJavaWrapper->ShowMap();
				}
			}
		}

		if (pJavaWrapper) {
			CPlayerPed* pLocalPed = nullptr;
			if (pNetGame->GetPlayerPool() && pNetGame->GetPlayerPool()->GetLocalPlayer()) {
				pLocalPed = pNetGame->GetPlayerPool()->GetLocalPlayer()->GetPlayerPed();
			}
			if (!pLocalPed && pGame) {
				pLocalPed = pGame->FindPlayerPed();
			}

			if (pLocalPed) {
				if (!pLocalPed->m_pPed) {
					pLocalPed->m_pPed = GamePool_FindPlayerPed();
				}

				bool isNearVeh = false;
				bool isInVeh = pLocalPed->IsInVehicle();
				if (!isInVeh) {
					CVehiclePool* pVehPool = pNetGame->GetVehiclePool();
					if (pVehPool) {
						VEHICLEID nearestId = pVehPool->FindNearestToLocalPlayerPed();
						if (nearestId != INVALID_VEHICLE_ID) {
							CVehicle* pVeh = pVehPool->GetAt(nearestId);
							if (pVeh && pVeh->m_pVehicle && pLocalPed->m_pPed) {
								float dist = pLocalPed->m_pPed->GetDistanceFromPoint(
									pVeh->m_pVehicle->GetPosition().x,
									pVeh->m_pVehicle->GetPosition().y,
									pVeh->m_pVehicle->GetPosition().z
								);
								if (dist < 4.5f) isNearVeh = true;
							}
						}
					}
				}
				static bool s_lastNearState = false;
				if (s_lastNearState != isNearVeh) {
					s_lastNearState = isNearVeh;
					pJavaWrapper->SetNearVehicle(isNearVeh);
				}
				static bool s_lastInVehState = false;
				if (s_lastInVehState != isInVeh) {
					s_lastInVehState = isInVeh;
					pJavaWrapper->SetInVehicle(isInVeh);
				}

				// Player Stats Update for Custom HUD
				if (pLocalPed->m_pPed) {
					CPedGTA* pPed = pLocalPed->m_pPed;

					float hp = pLocalPed->GetHealth();
					float maxHp = (pPed->m_fMaxHealth > 0.0f) ? pPed->m_fMaxHealth : 100.0f;
					float armour = pLocalPed->GetArmour();
					float breath = 100.0f;

					if (pPed->m_pPlayerData) {
						breath = pPed->m_pPlayerData->m_fBreath;
						if (breath > 100.0f) breath = 100.0f;
						if (breath < 0.0f) breath = 0.0f;
					}

					int money = pGame ? pGame->GetLocalMoney() : 0;

					int weaponId = 0;
					int ammo = 0;
					int inClip = 0;

					CWeapon* pWep = pLocalPed->GetCurrentWeaponSlot();
					if (pWep && pWep->dwType != WEAPON_UNARMED) {
						weaponId = (int)pWep->dwType;
						inClip = (int)pWep->dwAmmoInClip;
						ammo = (int)pWep->dwAmmo;
					} else {
						uint8_t activeSlot = pPed->m_nActiveWeaponSlot;
						if (activeSlot == 0 && pPed->m_pPlayerData) {
							uint8_t chosenSlot = pPed->m_pPlayerData->m_nChosenWeapon;
							if (chosenSlot < 13 && pPed->m_aWeapons[chosenSlot].dwType != WEAPON_UNARMED) {
								activeSlot = chosenSlot;
							}
						}
						if (activeSlot < 13) {
							CWeapon* pActiveWep = &pPed->m_aWeapons[activeSlot];
							weaponId = (int)pActiveWep->dwType;
							inClip = (int)pActiveWep->dwAmmoInClip;
							ammo = (int)pActiveWep->dwAmmo;
						}
					}

					bool isHudVisible = true;
					if (g_libGTASA) {
						uint8_t bScriptHidden = *(uint8_t*)(g_libGTASA + (VER_x32 ? 0x991FD8 : 0xC20DFC));
						if (bScriptHidden != 0) isHudVisible = false;
					}
					if (pNetGame && pNetGame->GetPlayerPool() && pNetGame->GetPlayerPool()->GetLocalPlayer()) {
						if (pNetGame->GetPlayerPool()->GetLocalPlayer()->IsSpectating()) {
							isHudVisible = false;
						}
					}

					static uint32_t s_dwLastHudUpdateTick = 0;
					uint32_t dwCurrentTick = GetTickCount();

					static float s_lastHp = -999.0f;
					static float s_lastArmour = -999.0f;
					static float s_lastBreath = -999.0f;
					static int s_lastMoney = -999;
					static int s_lastWeapon = -999;
					static int s_lastAmmo = -999;
					static int s_lastInClip = -999;
					static bool s_lastHudVisible = false;

					bool bChanged = (s_lastHp != hp || s_lastArmour != armour || s_lastBreath != breath ||
									 s_lastMoney != money || s_lastWeapon != weaponId ||
									 s_lastAmmo != ammo || s_lastInClip != inClip || s_lastHudVisible != isHudVisible);

					if (bChanged || (dwCurrentTick - s_dwLastHudUpdateTick) > 100) {
						s_dwLastHudUpdateTick = dwCurrentTick;
						s_lastHp = hp;
						s_lastArmour = armour;
						s_lastBreath = breath;
						s_lastMoney = money;
						s_lastWeapon = weaponId;
						s_lastAmmo = ammo;
						s_lastInClip = inClip;
						s_lastHudVisible = isHudVisible;

						float posX = pPed->GetPosition().x;
						float posY = pPed->GetPosition().y;

						pJavaWrapper->UpdatePlayerStats(hp, maxHp, armour, breath, money, weaponId, ammo, inClip, isHudVisible, posX, posY);
					}
				}
			}
		}
	}

	if (pAudioStream) {
		pAudioStream->Process();
	}

}

void InitGui()
{
	// new voice
	Plugin::OnPluginLoad();
	Plugin::OnSampLoad();

	std::string font_path = string_format("%sSAMP/fonts/%s", g_pszStorage, FONT_NAME);
	pUI = new UI(ImVec2(RsGlobal->maximumWidth, RsGlobal->maximumHeight), font_path.c_str());
	pUI->initialize();
	pUI->performLayout();
}

#include "game/multitouch.h"
#include "armhook/patch.h"
#include "util/CUtil.h"
void SetUpGLHooks();
extern "C" void RegisterAssetManagerJNI(JNIEnv* env);

jint JNI_OnLoad(JavaVM* vm, void* reserved)
{
	javaVM = vm;
	LOGI("SA-MP library loaded! Build time: " __DATE__ " " __TIME__);

	JNIEnv* env = nullptr;
	if (vm->GetEnv((void**)&env, JNI_VERSION_1_6) == JNI_OK && env != nullptr) {
		RegisterAssetManagerJNI(env);
	}

	g_libGTASA = CUtil::FindLib("libGTASA.so");
	if (g_libGTASA == 0x00) {
		LOGE("libGTASA.so address was not found! ");
		return JNI_VERSION_1_6;
	}

	g_libSAMP = CUtil::FindLib("libsamp.so");
	if (g_libSAMP == 0x00) {
		LOGE("libsamp.so address was not found! ");
		return JNI_VERSION_1_6;
	}

	firebase::crashlytics::Initialize();

	uintptr_t libgtasa = CUtil::FindLib("libGTASA.so");
	uintptr_t libsamp = CUtil::FindLib("libsamp.so");
	uintptr_t libc = CUtil::FindLib("libc.so");

	FLog("libGTASA.so: 0x%x", libgtasa);
	FLog("libsamp.so: 0x%x", libsamp);
	FLog("libc.so: 0x%x", libc);

	char str[100];

	sprintf(str, "0x%x", libgtasa);
	firebase::crashlytics::SetCustomKey("libGTASA.so", str);
	
	sprintf(str, "0x%x", libsamp);
	firebase::crashlytics::SetCustomKey("libsamp.so", str);

	sprintf(str, "0x%x", libc);
	firebase::crashlytics::SetCustomKey("libc.so", str);

	CHook::InitHookStuff();
	InstallSpecialHooks();
	ApplyPatches_level0();
    //SetUpGLHooks();
    InitRenderWareFunctions();
    MultiTouch::initialize();

	pGame = new CGame();

	//pVoice = new CVoice();
	//pVoice->Initialize(VOICE_FREQUENCY, CODEC_FREQUENCY, VOICE_SENDRRATE);

	//pthread_t thread;
	//pthread_create(&thread, 0, Init, 0);

	struct sigaction act;
	act.sa_sigaction = handler;
	sigemptyset(&act.sa_mask);
	act.sa_flags = SA_SIGINFO;
	sigaction(SIGSEGV, &act, &act_old);

	struct sigaction act1;
	act1.sa_sigaction = handler1;
	sigemptyset(&act1.sa_mask);
	act1.sa_flags = SA_SIGINFO;
	sigaction(SIGABRT, &act1, &act1_old);

	struct sigaction act2;
	act2.sa_sigaction = handler2;
	sigemptyset(&act2.sa_mask);
	act2.sa_flags = SA_SIGINFO;
	sigaction(SIGFPE, &act2, &act2_old);

	struct sigaction act3;
	act3.sa_sigaction = handler3;
	sigemptyset(&act3.sa_mask);
	act3.sa_flags = SA_SIGINFO;
	sigaction(SIGBUS, &act3, &act3_old);
		
	return JNI_VERSION_1_6;
}

uint32_t GetTickCount()
{
    return CTimer::m_snTimeInMillisecondsNonClipped;
}	

void FLog(const char* fmt, ...)
{
	char buffer[0xFF];
	static FILE* flLog = nullptr;
	const char* pszStorage = g_pszStorage;


	if (flLog == nullptr && pszStorage != nullptr)
	{
		sprintf(buffer, "%s/samp_log.txt", pszStorage);
		//LOGI("buffer: %s", buffer);
		flLog = fopen(buffer, "a");
	}

	memset(buffer, 0, sizeof(buffer));

	va_list arg;
	va_start(arg, fmt);
	vsnprintf(buffer, sizeof(buffer), fmt, arg);
	va_end(arg);

	LOGI("%s", buffer);
	firebase::crashlytics::Log(buffer);

	if (flLog == nullptr) return;
	fprintf(flLog, "%s\n", buffer);
	fflush(flLog);

	return;
}

void ChatLog(const char* fmt, ...)
{
	char buffer[0xFF];
	static FILE* flLog = nullptr;
	const char* pszStorage = g_pszStorage;


	if (flLog == nullptr && pszStorage != nullptr)
	{
		sprintf(buffer, "%s/chat_log.txt", pszStorage);
		flLog = fopen(buffer, "a");
	}

	memset(buffer, 0, sizeof(buffer));

	va_list arg;
	va_start(arg, fmt);
	vsnprintf(buffer, sizeof(buffer), fmt, arg);
	va_end(arg);

	if (flLog == nullptr) return;
	fprintf(flLog, "%s\n", buffer);
	fflush(flLog);

	return;
}

void MyLog(const char* fmt, ...)
{
	char buffer[0xFF];
	static FILE* flLog = nullptr;
	const char* pszStorage = g_pszStorage;


	if (flLog == nullptr && pszStorage != nullptr)
	{
		sprintf(buffer, "%s/samp_log.txt", pszStorage);
		//LOGI("buffer: %s", buffer);
		flLog = fopen(buffer, "a");
	}

	memset(buffer, 0, sizeof(buffer));

	va_list arg;
	va_start(arg, fmt);
	vsnprintf(buffer, sizeof(buffer), fmt, arg);
	va_end(arg);

	if (flLog == nullptr) return;
	fprintf(flLog, "%s\n", buffer);
	fflush(flLog);

	return;
}

void MyLog2(const char* fmt, ...)
{
	char buffer[0xFF];
	static FILE* flLog = nullptr;
	const char* pszStorage = g_pszStorage;


	if (flLog == nullptr && pszStorage != nullptr)
	{
		sprintf(buffer, "%s/samp_log.txt", pszStorage);
		//LOGI("buffer: %s", buffer);
		flLog = fopen(buffer, "a");
	}

	memset(buffer, 0, sizeof(buffer));

	va_list arg;
	va_start(arg, fmt);
	vsnprintf(buffer, sizeof(buffer), fmt, arg);
	va_end(arg);

	if (pUI) pUI->chat()->addDebugMessage(buffer);

	if (flLog == nullptr) return;
	fprintf(flLog, "%s\n", buffer);
	fflush(flLog);
	return;
}

void LogVoice(const char* fmt, ...)
{
	char buffer[0xFF];
	static FILE* flLog = nullptr;
	const char* pszStorage = g_pszStorage;

	if (flLog == nullptr && pszStorage != nullptr)
	{
		sprintf(buffer, "%sSAMP/%s", pszStorage, SV::kLogFileName);
		flLog = fopen(buffer, "w");
	}

	memset(buffer, 0, sizeof(buffer));

	va_list arg;
	va_start(arg, fmt);
	vsnprintf(buffer, sizeof(buffer), fmt, arg);
	va_end(arg);

	__android_log_write(ANDROID_LOG_INFO, "AXL", buffer);

	if (flLog == nullptr) return;
	fprintf(flLog, "%s\n", buffer);
	fflush(flLog);

	return;
}