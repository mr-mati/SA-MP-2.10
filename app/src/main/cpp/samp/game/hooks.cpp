#include <GLES2/gl2.h>
#include <cmath>
#include <mutex>
#include <unordered_set>
#include <string>
#include <algorithm>
#include <dirent.h>
#include "../main.h"
#include "../SafePointer.h"
#include "../vendor/armhook/patch.h"
#include "game.h"
#include "../net/netgame.h"
#include "../gui/gui.h"
#include "Textures/TextureDatabase.h"
#include "Textures/TextureDatabaseEntry.h"
#include "Textures/TextureDatabaseRuntime.h"
#include "Scene.h"
#include "sprite2d.h"
#include "Entity/PlayerPedGta.h"
#include "Pools.h"
#include "java/jniutil.h"
#include "game/Models/ModelInfo.h"
#include "MatrixLink.h"
#include "MatrixLinkList.h"
#include "game/Collision/Collision.h"
#include "game/Collision/ColModel.h"
#include "TxdStore.h"
#include "util/CUtil.h"
#include "Coronas.h"
#include "multitouch.h"
#include "Streaming.h"
#include "References.h"
#include "VisibilityPlugins.h"
#include "game/Animation/AnimManager.h"
#include "Tasks/TaskManager.h"
#include "FileLoader.h"
#include "Renderer.h"
#include "CrossHair.h"
#include "World.h"
#include "Widgets/WidgetRadar.h"
#include "Widgets/TouchInterface.h"

extern UI* pUI;
extern CGame* pGame;
extern CNetGame *pNetGame;
extern MaterialTextGenerator* pMaterialTextGenerator;

uint8_t byteInternalPlayer = 0;
CPedGTA* dwCurPlayerActor = 0;
uint8_t byteCurPlayer = 0;

extern "C" uintptr_t get_lib()
{
	return g_libGTASA;
}
// 0.3.7
PLAYERID FindPlayerIDFromGtaPtr(CEntityGTA* pEntity)
{
	if (pEntity == nullptr) return INVALID_PLAYER_ID;

	CPlayerPool* pPlayerPool = pNetGame->GetPlayerPool();
	CVehiclePool* pVehiclePool = pNetGame->GetVehiclePool();

	PLAYERID PlayerID = pPlayerPool->FindRemotePlayerIDFromGtaPtr((CPedGTA*)pEntity);
	if (PlayerID != INVALID_PLAYER_ID) return PlayerID;

	VEHICLEID VehicleID = pVehiclePool->FindIDFromGtaPtr((CVehicleGTA*)pEntity);
	if (VehicleID != INVALID_VEHICLE_ID)
	{
		for (PLAYERID i = 0; i < MAX_PLAYERS; i++)
		{
			CRemotePlayer* pRemotePlayer = pPlayerPool->GetAt(i);
			if (pRemotePlayer && pRemotePlayer->CurrentVehicleID() == VehicleID) {
				return i;
			}
		}
	}

	return INVALID_PLAYER_ID;
}
// 0.3.7
PLAYERID FindActorIDFromGtaPtr(CPedGTA* pPed)
{
	if (pPed) {
		return pNetGame->GetActorPool()->FindIDFromGtaPtr(pPed);
	}

	return INVALID_PLAYER_ID;
}

/* =============================================================================== */

void RenderEffects() {
//	RenderEffects();
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x0059DA40 + 1 : 0x6C1D6C));
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005BE914 + 1 : 0x6E2FB4));
//    CRopes::Render();
//    CGlass::Render();
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005A6BC8 + 1 : 0x6CA5D0));
    CVisibilityPlugins::RenderReallyDrawLastObjects();
    CCoronas::Render();

    // FIXME
    CCamera& TheCamera = *reinterpret_cast<CCamera*>(g_libGTASA + (VER_x32 ? 0x00951FA8 : 0xBBA8D0));
    auto g_fx = *(uintptr_t *) (g_libGTASA + (VER_x32 ? 0x00820520 : 0xA062A8));
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x00363DF0 + 1 : 0x433F54), &g_fx, TheCamera.m_pRwCamera, false);

    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005CBBAC + 1 : 0x6F054C));
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x0059BF84 + 1 : 0x6C0268));
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005A1C38 + 1 : 0x6C552C));
    //   CClouds::VolumetricCloudsRender();
////    if (CHeli::NumberOfSearchLights || CTheScripts::NumberOfScriptSearchLights) {
////        CHeli::Pre_SearchLightCone();
////        CHeli::RenderAllHeliSearchLights();
////        CTheScripts::RenderAllSearchLights();
////        CHeli::Post_SearchLightCone();
////    }
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005E3390 + 1 : 0x708DF0));
////    if (CReplay::Mode != MODE_PLAYBACK && !CPad::GetPad(0)->DisablePlayerControls) {
////        FindPlayerPed()->DrawTriangleForMouseRecruitPed();
////    }
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005C0B14 + 1 : 0x6E50CC));
//    //CVehicleRecording::Render();
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005B19D0 + 1 : 0x6D6068));
//    //CRenderer::RenderFirstPersonVehicle();
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x005B5F78 + 1 : 0x6DA2B8));

    //DebugModules::Render3D();
}

/*void MainLoop();
void(*Render2dStuff)();
void Render2dStuff_hook()
{
    Render2dStuff();
    if(pNetGame)
    {
        CTextDrawPool* pTextDrawPool = pNetGame->GetTextDrawPool();
        if(pTextDrawPool) pTextDrawPool->Draw();
    }
    if (pUI) pUI->render();
    return;
}*/
void Render2dStuff()
{
    static bool bRender2dLogged = false;
    if (!bRender2dLogged) {
        FLog("[DIAG] Render2dStuff entry: active and rendering 2D elements");
        bRender2dLogged = true;
    }

    if( CHook::CallFunction<bool>(g_libGTASA + (VER_x32 ? 0x001BB7F4 + 1 : 0x24EA90)) ) // emu_IsAltRenderTarget()
        CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x001BC20C + 1 : 0x24F5B8)); // emu_FlushAltRenderTarget()

    RwRenderStateSet(rwRENDERSTATEZTESTENABLE, RWRSTATE(FALSE));
    RwRenderStateSet(rwRENDERSTATEZWRITEENABLE, RWRSTATE(FALSE));
    RwRenderStateSet(rwRENDERSTATEVERTEXALPHAENABLE, RWRSTATE(TRUE));
    RwRenderStateSet(rwRENDERSTATESRCBLEND, RWRSTATE(rwBLENDSRCALPHA));
    RwRenderStateSet(rwRENDERSTATEDESTBLEND, RWRSTATE(rwBLENDINVSRCALPHA));
    RwRenderStateSet(rwRENDERSTATEFOGENABLE, RWRSTATE(rwRENDERSTATENARENDERSTATE));
    RwRenderStateSet(rwRENDERSTATECULLMODE, RWRSTATE(rwCULLMODECULLNONE));

    if (g_bCustomHudEnabled)
    {
        *(uint8_t*)(g_libGTASA + (VER_x32 ? 0x819D88 : 0x9FF3A8)) = 0;
        // CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x00437B0C + 1 : 0x51CFF0)); // CHud::DrawRadar
        CHook::CallFunction<void>("_ZN4CHud14DrawCrossHairsEv"); // CHud::DrawCrossHairs

        if (CTouchInterface::m_pWidgets) {
            if (CTouchInterface::m_pWidgets[WIDGET_SWAP_WEAPONS]) {
                CTouchInterface::m_pWidgets[WIDGET_SWAP_WEAPONS]->m_bEnabled = false;
            }
            if (CTouchInterface::m_pWidgets[WIDGET_RADAR]) {
                CTouchInterface::m_pWidgets[WIDGET_RADAR]->m_bEnabled = false;
            }
        }
    }
    else
    {
        *(uint8_t*)(g_libGTASA + (VER_x32 ? 0x819D88 : 0x9FF3A8)) = 1;
        CHook::CallFunction<void>("_ZN4CHud4DrawEv");

        if (CTouchInterface::m_pWidgets && CTouchInterface::m_pWidgets[WIDGET_SWAP_WEAPONS]) {
            CTouchInterface::m_pWidgets[WIDGET_SWAP_WEAPONS]->m_bEnabled = true;
        }
    }
    //	GPS::Draw();
    //
    ((void(*)(bool) )(g_libGTASA + (VER_x32 ? 0x002B0BD8 + 1 : 0x36FB00)) )(false); // CTouchInterface::DrawAll

    CHook::CallFunction<void>("_Z12emu_GammaSeth", 1);

    ((void (*)(bool)) (g_libGTASA + (VER_x32 ? 0x0054BDD4 + 1 : 0x66B678)))(1u); // CMessages::Display - gametext
    ((void (*)(bool)) (g_libGTASA + (VER_x32 ? 0x005A9120 + 1 : 0x6CCEA0)))(1u); // CFont::RenderFontBuffer
    CHook::CallFunction<void>("_Z12emu_GammaSeth", 0);

    if(pNetGame)
    {
        CObjectPool* pObjectPool = pNetGame->GetObjectPool();
        if(pObjectPool) pObjectPool->ProcessMaterialText();

        CTextDrawPool* pTextDrawPool = pNetGame->GetTextDrawPool();
        if(pTextDrawPool) pTextDrawPool->Draw();
    }

    if (pUI) pUI->render();
}

/* =============================================================================== */

int (*CRadar__SetCoordBlip)(int r0, float X, float Y, float Z, int r4, int r5, char* name);
int CRadar__SetCoordBlip_hook(int r0, float X, float Y, float Z, int r4, int r5, char* name)
{
	if(pNetGame && !strncmp(name, "CODEWAY", 7))
	{
		float fFindZ = CWorld::FindGroundZForCoord(X, Y) + 1.5f;

		if(pNetGame->GetGameState() != GAMESTATE_CONNECTED) return 0;

		RakNet::BitStream bsSend;
		bsSend.Write(X);
		bsSend.Write(Y);
		bsSend.Write(fFindZ);
		pNetGame->GetRakClient()->RPC(&RPC_MapMarker, &bsSend, HIGH_PRIORITY, RELIABLE, 0, false, UNASSIGNED_NETWORK_ID, nullptr);
	}

	return CRadar__SetCoordBlip(r0, X, Y, Z, r4, r5, name);
}

/* =============================================================================== */

void(*CRadar_DrawRadarGangOverlay)(uint32_t unk);
void CRadar_DrawRadarGangOverlay_hook(uint32_t unk)
{
	if (pNetGame)
	{
		CGangZonePool *pGangZonePool = pNetGame->GetGangZonePool();
		if (pGangZonePool) {
			pGangZonePool->Draw(unk);
		}
	}
}

/* =============================================================================== */

typedef struct {
    CVector     vecPosObject;
    CQuaternion m_qRotation;
    int32       wModelIndex;
    union {
        struct { // CFileObjectInstanceType
            uint32 m_nAreaCode : 8;
            uint32 m_bRedundantStream : 1;
            uint32 m_bDontStream : 1; // Merely assumed, no countercheck possible.
            uint32 m_bUnderwater : 1;
            uint32 m_bTunnel : 1;
            uint32 m_bTunnelTransition : 1;
            uint32 m_nReserved : 19;
        };
        uint32 m_nInstanceType;
    };
    int32 m_nLodInstanceIndex; // -1 - without LOD model
} stLoadObjectInstance;
VALIDATE_SIZE(stLoadObjectInstance, (VER_x32 ? 0x28 : 0x28));

extern int iBuildingToRemoveCount;
extern REMOVEBUILDING_DATA BuildingToRemove[1000];

int (*CFileLoader__LoadObjectInstance)(stLoadObjectInstance *thiz);
int CFileLoader__LoadObjectInstance_hook(stLoadObjectInstance *thiz) {
	if (thiz) {
		if (iBuildingToRemoveCount >= 1) {
			for (int i = 0; i < iBuildingToRemoveCount; i++)
			{
				float fDistance = GetDistance(BuildingToRemove[i].vecPos, thiz->vecPosObject);
				if (fDistance <= BuildingToRemove[i].fRange) {
					if (BuildingToRemove[i].dwModel == -1 || thiz->wModelIndex == (uint16_t) BuildingToRemove[i].dwModel) {
						thiz->wModelIndex = 19300;
                        //thiz->vecPosObject = 0.0f;
						break;
					}
				}
			}
		}
	}

	return CFileLoader__LoadObjectInstance(thiz);
}

extern int iBuildingToRemoveCount;
extern std::list<REMOVE_BUILDING_DATA> RemoveBuildingData;
void (*CEntity_Render)(CEntityGTA* pEntity);
int g_iLastRenderedObject;
void CEntity_Render_hook(CEntityGTA* pEntity)
{
    if (!pEntity || (uintptr_t)pEntity < 0x10000 || ((uintptr_t)pEntity & 3) != 0) return;
    if (!IsValidReadPtr(pEntity, sizeof(void*))) return;

    if (pEntity->m_pRwObject == nullptr) return;
    uintptr_t rwObj = (uintptr_t)pEntity->m_pRwObject;
    if (rwObj < 0x10000 || (rwObj & 3) != 0 || !IsValidReadPtr((void*)rwObj, 8)) return;

    if (pEntity->m_matrix) {
        uintptr_t mat = (uintptr_t)pEntity->m_matrix;
        if (mat < 0x10000 || (mat & 3) != 0 || !IsValidReadPtr((void*)mat, 8)) return;
    }

    g_iLastRenderedObject = pEntity->GetModelId();
    if (CEntity_Render && IsValidReadPtr((void*)CEntity_Render, 4)) {
        SAFE_NATIVE_CALL(CEntity_Render(pEntity));
    }
}

static bool (*CEntity_HasPreRenderEffects_orig)(CEntityGTA* thiz) = nullptr;
static bool CEntity_HasPreRenderEffects_hook(CEntityGTA* thiz) {
    if (!thiz || (uintptr_t)thiz < 0x10000 || ((uintptr_t)thiz & 3) != 0 || !IsValidReadPtr(thiz, sizeof(void*))) {
        return false;
    }
    if (CEntity_HasPreRenderEffects_orig && IsValidReadPtr((void*)CEntity_HasPreRenderEffects_orig, 4)) {
        return CEntity_HasPreRenderEffects_orig(thiz);
    }
    return false;
}

static void (*CEntity_SetModelIndexNoCreate_orig)(CEntityGTA* thiz, uint32_t modelIndex) = nullptr;
static void CEntity_SetModelIndexNoCreate_hook(CEntityGTA* thiz, uint32_t modelIndex) {
    if (!thiz || (uintptr_t)thiz < 0x10000 || ((uintptr_t)thiz & 3) != 0 || !IsValidReadPtr(thiz, sizeof(void*))) {
        return;
    }
    if (CEntity_SetModelIndexNoCreate_orig && IsValidReadPtr((void*)CEntity_SetModelIndexNoCreate_orig, 4)) {
        CEntity_SetModelIndexNoCreate_orig(thiz, modelIndex);
    }
}

static uintptr_t (*CAutomobile_SpawnFlyingComponent_orig)(uintptr_t thiz, int nodeIndex, uint32_t uiCollisionType) = nullptr;
static uintptr_t CAutomobile_SpawnFlyingComponent_hook(uintptr_t thiz, int nodeIndex, uint32_t uiCollisionType) {
    if (!thiz || (uintptr_t)thiz < 0x10000 || ((uintptr_t)thiz & 3) != 0 || !IsValidReadPtr((void*)thiz, 8)) {
        return 0;
    }
    if (CAutomobile_SpawnFlyingComponent_orig && IsValidReadPtr((void*)CAutomobile_SpawnFlyingComponent_orig, 4)) {
        return CAutomobile_SpawnFlyingComponent_orig(thiz, nodeIndex, uiCollisionType);
    }
    return 0;
}

static float (*CEntity_GetDistanceFromCentreOfMassToBaseOfModel_orig)(void* thiz) = nullptr;
static float CEntity_GetDistanceFromCentreOfMassToBaseOfModel_hook(void* thiz) {
    if (!thiz || (uintptr_t)thiz < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return 0.0f;

    auto* pEntity = reinterpret_cast<CEntityGTA*>(thiz);
    int modelId = pEntity->m_nModelIndex;
    CBaseModelInfo* mi = (modelId >= 0 && modelId < CModelInfo::NUM_MODEL_INFOS) ? CModelInfo::GetModelInfo(modelId) : nullptr;

    if (!mi || !mi->m_pColModel || !IsValidReadPtr(mi->m_pColModel, sizeof(void*))) {
        return 0.0f;
    }

    if (CEntity_GetDistanceFromCentreOfMassToBaseOfModel_orig && IsValidReadPtr((void*)CEntity_GetDistanceFromCentreOfMassToBaseOfModel_orig, 4)) {
        return CEntity_GetDistanceFromCentreOfMassToBaseOfModel_orig(thiz);
    }
    return 0.0f;
}

static void (*CTheScripts_ClearSpaceForMissionEntity_orig)(const CVector* pos, CEntityGTA* pEntity) = nullptr;
static void CTheScripts_ClearSpaceForMissionEntity_hook(const CVector* pos, CEntityGTA* pEntity) {
    if (!pEntity || (uintptr_t)pEntity < 0x10000 || !IsValidReadPtr(pEntity, sizeof(void*))) return;

    int modelId = pEntity->m_nModelIndex;
    CBaseModelInfo* mi = (modelId >= 0 && modelId < CModelInfo::NUM_MODEL_INFOS) ? CModelInfo::GetModelInfo(modelId) : nullptr;
    if (!mi || !mi->m_pColModel || !IsValidReadPtr(mi->m_pColModel, sizeof(void*))) return;

    if (CTheScripts_ClearSpaceForMissionEntity_orig && IsValidReadPtr((void*)CTheScripts_ClearSpaceForMissionEntity_orig, 4)) {
        CTheScripts_ClearSpaceForMissionEntity_orig(pos, pEntity);
    }
}

static void (*CEntity_CreateRwObject_orig)(void* thiz) = nullptr;
static void CEntity_CreateRwObject_hook(void* thiz) {
    if (!thiz || (uintptr_t)thiz < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return;

    auto* pEntity = reinterpret_cast<CEntityGTA*>(thiz);
    int modelId = pEntity->m_nModelIndex;
    CBaseModelInfo* mi = (modelId >= 0 && modelId < CModelInfo::NUM_MODEL_INFOS) ? CModelInfo::GetModelInfo(modelId) : nullptr;

    if (!mi || !IsValidReadPtr(mi, sizeof(void*))) return;

    if (CEntity_CreateRwObject_orig && IsValidReadPtr((void*)CEntity_CreateRwObject_orig, 4)) {
        CEntity_CreateRwObject_orig(thiz);
    }
}

/* =============================================================================== */

/* =============================================================================== */

void (*CObject_Render)(CObjectGta* thiz);
void CObject_Render_hook(CObjectGta* thiz)
{
	if(thiz == nullptr || (uintptr_t)thiz < 0x10000 || ((uintptr_t)thiz & 3) != 0 || !IsValidReadPtr(thiz, sizeof(void*))) return;
	if(thiz->m_pRwObject == nullptr) return;
	uintptr_t rwObj = (uintptr_t)thiz->m_pRwObject;
	if(rwObj < 0x10000 || (rwObj & 3) != 0 || !IsValidReadPtr((void*)rwObj, 8)) return;

	SavedMaterialState savedState{};
	bool bMaterialsSaved = false;

	if(pNetGame)
	{
		CObjectPool *pObjectPool = pNetGame->GetObjectPool();
		if(pObjectPool && IsValidReadPtr(pObjectPool, sizeof(void*)))
		{
			CObject *pObject = pObjectPool->FindObjectFromGtaPtr(thiz);
			if(pObject && IsValidReadPtr(pObject, sizeof(void*)) && pObject->m_pEntity)
			{
				CEntityGTA* pEntity = pObject->m_pEntity;
				if (IsValidReadPtr(pEntity, sizeof(void*)))
				{
					uintptr_t pRwObject = (uintptr_t)pEntity->m_pRwObject;
					if(pRwObject && pRwObject >= 0x10000 && (pRwObject & 3) == 0 && IsValidReadPtr((void*)pRwObject, 8))
					{
						uint8_t type = *(uint8_t*)pRwObject;
						if(pObject->m_bHasMaterial || pObject->m_bHasMaterialText)
						{
							if(type == 1) { // Atomic
								SaveAndApplyObjectMaterials((RpAtomic*)pRwObject, pObject, &savedState);
								bMaterialsSaved = true;
							}
						}
					}
				}
			}
		}
	}

	if (CObject_Render && IsValidReadPtr((void*)CObject_Render, 4)) {
		SAFE_NATIVE_CALL(CObject_Render(thiz));
	}

	if (bMaterialsSaved && thiz->m_pRwObject) {
		uintptr_t pRwObject = (uintptr_t)thiz->m_pRwObject;
		if (pRwObject >= 0x10000 && (pRwObject & 3) == 0) {
			uint8_t type = *(uint8_t*)pRwObject;
			if (type == 1) {
				RestoreObjectMaterials((RpAtomic*)pRwObject, &savedState);
			}
		}
	}
}

/*((void (*)(void))(g_libGTASA + 0x5D1F48 + 1))();
				CObject_Render(thiz);
				// ActivateDirectional
				((void (*)(void))(g_libGTASA + 0x5D1F5C + 1))();*/
/* =============================================================================== */

/* =============================================================================== */

bool NotifyEnterVehicle(CVehicleGTA *_pVehicle)
{
	if(!pNetGame) {
		return false;
	}

	CVehiclePool *pVehiclePool = pNetGame->GetVehiclePool();
	if(!pVehiclePool) {
		return false;
	}

	CVehicle *pVehicle = nullptr;
	VEHICLEID VehicleID = pVehiclePool->FindIDFromGtaPtr(_pVehicle);

	if(VehicleID <= 0 || VehicleID >= MAX_VEHICLES) {
		return false;
	}

	if(!pVehiclePool->GetSlotState(VehicleID)) {
		return false;
	}

	pVehicle = pVehiclePool->GetAt(VehicleID);
	if(!pVehicle) {
		return false;
	}

	CLocalPlayer *pLocalPlayer = pNetGame->GetPlayerPool()->GetLocalPlayer();

	if(pLocalPlayer) {
		FLog("Vehicle ID: %d", VehicleID);
		pLocalPlayer->SendEnterVehicleNotification(VehicleID, false);
	}

	return true;
}

int (*TaskEnterVehicle)(uintptr_t a1, uintptr_t a2);
int TaskEnterVehicleHook(uintptr_t a1, uintptr_t a2)
{
    if(!NotifyEnterVehicle((CVehicleGTA*)a1)) {
        return false;
    }

    // CTask::operator new
    uintptr_t pTask = ((uintptr_t (*)(void))(g_libGTASA + (VER_x32 ? 0x4D6A70:0x5D7414)))();

    // CTaskComplexEnterCarAsDriver::CTaskComplexEnterCarAsDriver
    ((void (__fastcall *)(uintptr_t, uintptr_t))(g_libGTASA + (VER_x32 ? 0x4F6FE0:0x6007E0)))(pTask, a1);

    // CTaskManager::SetTask
    ((int (__fastcall *)(uintptr_t, uintptr_t, int, int))(g_libGTASA + (VER_x32 ? 0x53397A:0x64E084)))(a2, pTask, 3, 0);

    return true;
}

void (*CTaskComplexLeaveCar)(uintptr_t** thiz, CVehicleGTA* pVehicle, int iTargetDoor, int iDelayTime, bool bSensibleLeaveCar, bool bForceGetOut);
void CTaskComplexLeaveCar_hook(uintptr_t** thiz, CVehicleGTA* pVehicle, int iTargetDoor, int iDelayTime, bool bSensibleLeaveCar, bool bForceGetOut)
{
	uintptr_t dwRetAddr = (uintptr_t)__builtin_return_address(0);
	dwRetAddr -= g_libGTASA;

	if (dwRetAddr == 0x409A42+1 || dwRetAddr == 0x40A818+1)
	{
		if (pNetGame)
		{
			CPedGTA* pPlayerPed = GamePool_FindPlayerPed();
			if (pPlayerPed && (CVehicleGTA*)pPlayerPed->pVehicle == pVehicle)
			{
				CVehiclePool* pVehiclePool = pNetGame->GetVehiclePool();
				if (pVehiclePool)
				{
					VEHICLEID VehicleID = pVehiclePool->FindIDFromGtaPtr((CVehicleGTA*)pPlayerPed->pVehicle);
					if (VehicleID != INVALID_VEHICLE_ID)
					{
						CVehicle* pVehicleObj = pVehiclePool->GetAt(VehicleID);
						CLocalPlayer* pLocalPlayer = (pNetGame->GetPlayerPool()) ? pNetGame->GetPlayerPool()->GetLocalPlayer() : nullptr;
						if (pVehicleObj && pLocalPlayer)
						{
							if (pVehicleObj->IsATrainPart())
							{
								RwMatrix mat = pVehicleObj->m_pVehicle->GetMatrix().ToRwMatrix();
								pLocalPlayer->GetPlayerPed()->RemoveFromVehicleAndPutAt(mat.pos.x + 2.5f, mat.pos.y + 2.5f, mat.pos.z);
							}
							else
							{
								pLocalPlayer->SendExitVehicleNotification(VehicleID);
							}
						}
					}
				}
			}
		}
	}

	(*CTaskComplexLeaveCar)(thiz, pVehicle, iTargetDoor, iDelayTime, bSensibleLeaveCar, bForceGetOut);
}

/* =============================================================================== */

uint32_t CRadar__GetRadarTraceColor(uint32_t color, uint8_t bright, uint8_t friendly)
{
    return TranslateColorCodeToRGBA(color);
}

#if VER_x32
uint32_t CHudColours__GetIntColour(uint32 colour_id)
{
	return TranslateColorCodeToRGBA(colour_id);
}
#else
uint32_t CHudColours__GetIntColour(uintptr* thiz, uint8 colour_id)
{
    return TranslateColorCodeToRGBA(colour_id);
}
#endif

/* =============================================================================== */

void (*AND_TouchEvent)(int type, int num, int posX, int posY);
void AND_TouchEvent_hook(int type, int num, int posX, int posY)
{
	// imgui
	//bool bRet = pUI->OnTouchEvent(type, num, posX, posY);

	if (pGame->IsGamePaused())
		return AND_TouchEvent(type, num, posX, posY);

	if (pUI != nullptr)
	{
		switch (type)
		{
			case 2: // push
				pUI->touchEvent(ImVec2(posX, posY), TouchType::push);
				break;

			case 3: // move
				pUI->touchEvent(ImVec2(posX, posY), TouchType::move);
				break;

			case 1: // pop
				pUI->touchEvent(ImVec2(posX, posY), TouchType::pop);
				break;
		}

        if (pUI->keyboard()->visible() || pUI->dialog()->visible()) {
            AND_TouchEvent(1, 0, 0, 0);
            return;
        }
        else
        {
            if (pNetGame && pNetGame->GetTextDrawPool())
            {
                if (!pNetGame->GetTextDrawPool()->onTouchEvent(type, num, posX, posY)) {
                    return AND_TouchEvent(1, 0, 0, 0);
                }
            }
        }
	}

	if (pGame->IsGameInputEnabled())
		AND_TouchEvent(type, num, posX, posY);
	else
		AND_TouchEvent(1, 0, 0, 0);
}

/* =============================================================================== */

/* =============================================================================== */

/* =============================================================================== */

uint32_t (*CPed__GetWeaponSkill)(CPedGTA *thiz);
uint32_t CPed__GetWeaponSkill_hook(CPedGTA *thiz)
{
	bool bWeaponSkillStored = false;

	dwCurPlayerActor = thiz;
	byteInternalPlayer = CWorld::PlayerInFocus;
	byteCurPlayer = FindPlayerNumFromPedPtr(dwCurPlayerActor);

	if(dwCurPlayerActor && byteCurPlayer != 0 && CWorld::PlayerInFocus == 0)
	{
		GameStoreLocalPlayerSkills();
		GameSetRemotePlayerSkills(byteCurPlayer);
		bWeaponSkillStored = true;
	}

	// CPed::GetWeaponSkill
	uint32_t result = (( uint32_t (*)(CPedGTA *, uint32_t))(g_libGTASA+0x4A55E2+1))(thiz, thiz->m_aWeapons[thiz->m_nActiveWeaponSlot].dwType);

	if(bWeaponSkillStored)
	{
		GameSetLocalPlayerSkills();
		bWeaponSkillStored = false;
	}

	return result;
}

/* =============================================================================== */

extern CPlayerPed* g_pCurrentFiredPed;
extern BULLET_DATA* g_pCurrentBulletData;

extern int g_iLagCompensationMode;

void SendBulletSync(CVector* vecOrigin, CVector* a2, CColPoint *colPoint, CEntityGTA** ppEntity)
{
    CMatrix mat1, mat2;

    static BULLET_DATA bulletData;
    memset(&bulletData, 0, sizeof(BULLET_DATA));

    bulletData.vecOrigin.x = vecOrigin->x;
    bulletData.vecOrigin.y = vecOrigin->y;
    bulletData.vecOrigin.z = vecOrigin->z;

    bulletData.vecPos.x = colPoint->m_vecPoint.x;
    bulletData.vecPos.y = colPoint->m_vecPoint.y;
    bulletData.vecPos.z = colPoint->m_vecPoint.z;

    if (ppEntity)
    {
        CEntityGTA* pEntity = *ppEntity;
        if (pEntity)
        {
            if (g_iLagCompensationMode != 0)
            {
                bulletData.vecOffset.x = colPoint->m_vecPoint.x - pEntity->m_matrix->m_pos.x;
                bulletData.vecOffset.y = colPoint->m_vecPoint.y - pEntity->m_matrix->m_pos.y;
                bulletData.vecOffset.z = colPoint->m_vecPoint.z - pEntity->m_matrix->m_pos.z;
            }
            else
            {
                memset(&mat1, 0, sizeof(CMatrix));
                memset(&mat2, 0, sizeof(CMatrix));
                // RwMatrixOrthoNormalize
                auto entMat = pEntity->GetMatrix().ToRwMatrix();
                RwMatrixOrthoNormalize(reinterpret_cast<RwMatrix *>(&mat2), &entMat);
                // RwMatrixInvert
                Invert(mat1, mat2);

                ProjectMatrix(&bulletData.vecOffset, &mat1, &colPoint->m_vecPoint);
            }

            bulletData.pEntity = pEntity;
        }
        else bulletData.vecOffset = 0;
    }

    pGame->FindPlayerPed()->ProcessBulletData(&bulletData);
}

extern bool g_customFire;
/* 0.3.7 */
uint32_t(*CWeapon__FireInstantHit)(CWeapon* thiz, CPedGTA* pFiringEntity, CVector* vecOrigin, CVector* muzzlePosn, CEntityGTA* targetEntity,
								  CVector* target, CVector* originForDriveBy, bool arg6, bool muzzle);
uint32_t CWeapon__FireInstantHit_hook(CWeapon* thiz, CPedGTA* pFiringEntity, CVector* vecOrigin, CVector* muzzlePosn, CEntityGTA* targetEntity,
									 CVector* target, CVector* originForDriveBy, bool arg6, bool muzzle)
{
	if (pNetGame && pNetGame->GetPlayerPool()->GetLocalPlayer()->GetPlayerPed()->m_pPed)		// CWeapon::Fire
    {
       	if(pFiringEntity != GamePool_FindPlayerPed())
			return muzzle;

		if(pNetGame)
		{
            pNetGame->GetPlayerPool()->ApplyCollisionChecking();
		}

		if(pGame)
		{
			CPlayerPed *pPlayerPed = pGame->FindPlayerPed();
			if(pPlayerPed)
				pPlayerPed->FireInstant();
		}

		if(pNetGame)
		{
            pNetGame->GetPlayerPool()->ResetCollisionChecking();
		}

		return muzzle;
    }

    return CWeapon__FireInstantHit(thiz, pFiringEntity, vecOrigin, muzzlePosn, targetEntity,
                                  target, originForDriveBy, arg6, muzzle);
}

bool g_bForceWorldProcessLineOfSight = false;
uint32_t (*CWeapon__ProcessLineOfSight)(CVector *vecOrigin, CVector *vecEnd, CVector *vecPos, CPedGTA **ppEntity, CWeapon *pWeaponSlot, CPedGTA **ppEntity2, bool b1, bool b2, bool b3, bool b4, bool b5, bool b6, bool b7);
uint32_t CWeapon__ProcessLineOfSight_hook(CVector *vecOrigin, CVector *vecEnd, CVector *vecPos, CPedGTA **ppEntity, CWeapon *pWeaponSlot, CPedGTA **ppEntity2, bool b1, bool b2, bool b3, bool b4, bool b5, bool b6, bool b7)
{
    uintptr_t dwRetAddr = 0;
    GET_LR(dwRetAddr);

    FLog("dwRetAddr CWeapon__ProcessLineOfSight_hook 0x%llx", dwRetAddr);
#if VER_x32
    if(dwRetAddr >= 0x005DC178 && dwRetAddr <= 0x005DD684)
		g_bForceWorldProcessLineOfSight = true;
#else
    if(dwRetAddr >= 0x701494 && dwRetAddr <= 0x702B18)
        g_bForceWorldProcessLineOfSight = true;
#endif

    return CWeapon__ProcessLineOfSight(vecOrigin, vecEnd, vecPos, ppEntity, pWeaponSlot, ppEntity2, b1, b2, b3, b4, b5, b6, b7);
}

uint32_t(*CWorld__ProcessLineOfSight)(CVector*, CVector*, CColPoint *colPoint, CEntityGTA**, bool, bool, bool, bool, bool, bool, bool, bool);

static bool (*CCollision__TestLineOfSight_orig)(const CColLine& line, const CMatrix& matrix, CColModel& colModel, bool b1, bool b2) = nullptr;
static bool CCollision__TestLineOfSight_hook(const CColLine& line, const CMatrix& matrix, CColModel& colModel, bool b1, bool b2) {
    if (!IsValidReadPtr((void*)&matrix, sizeof(CMatrix))) return false;

    // validate matrix floats
    if (std::isnan(matrix.m_pos.x) || std::isnan(matrix.m_pos.y) || std::isnan(matrix.m_pos.z) ||
        std::isinf(matrix.m_pos.x) || std::isinf(matrix.m_pos.y) || std::isinf(matrix.m_pos.z)) return false;

    if (std::abs(matrix.m_pos.x) > 20000.0f || std::abs(matrix.m_pos.y) > 20000.0f || std::abs(matrix.m_pos.z) > 20000.0f) return false;

    if (!IsValidReadPtr((void*)&colModel, 4)) return false;

    if (CCollision__TestLineOfSight_orig) {
        return CCollision__TestLineOfSight_orig(line, matrix, colModel, b1, b2);
    }
    return false;
}

uint32_t CWorld__ProcessLineOfSight_hook(CVector* vecOrigin, CVector* vecEnd, CColPoint *colPoint, CEntityGTA** ppEntity,
										bool b1, bool b2, bool b3, bool b4, bool b5, bool b6, bool b7, bool b8)
{
    uintptr_t dwRetAddr = 0;
    GET_LR(dwRetAddr);

    if(dwRetAddr == (VER_x32 ? 0x005dd0b0 + 1 : 0x70253C) || g_bForceWorldProcessLineOfSight)
    {
        g_bForceWorldProcessLineOfSight = false;
		//LOGI("CWorld_ProcessLineOfSight iLagCompensationMode: %d", g_iLagCompensationMode);
        static CVector vecPosPlusOffset;

		if (g_iLagCompensationMode != 2)
		{
			if (g_pCurrentFiredPed != pGame->FindPlayerPed())
			{
				if (g_pCurrentBulletData && g_pCurrentBulletData->pEntity)
				{
					if (*(uintptr_t*)(g_pCurrentBulletData->pEntity) != g_libGTASA+(VER_x32 ? 0x667D18:0x8300A0)) // CPlaceable
					{
                        if (g_iLagCompensationMode)
                        {
                            vecPosPlusOffset.x = g_pCurrentBulletData->pEntity->GetPosition().x + g_pCurrentBulletData->vecOffset.x;
                            vecPosPlusOffset.y = g_pCurrentBulletData->pEntity->GetPosition().y + g_pCurrentBulletData->vecOffset.y;
                            vecPosPlusOffset.z = g_pCurrentBulletData->pEntity->GetPosition().z + g_pCurrentBulletData->vecOffset.z;
                        }
                        else
                        {
                            //FLog("vecPosPlusOffset %f %f %f", vecPosPlusOffset.x, vecPosPlusOffset.y, vecPosPlusOffset.z);
                            //FLog("pEntity->GetMatrix().m_up %f %f %f", g_pCurrentBulletData->pEntity->GetMatrix().m_up.x, g_pCurrentBulletData->pEntity->GetMatrix().m_up.y, g_pCurrentBulletData->pEntity->GetMatrix().m_up.z);
                            //FLog("g_pCurrentBulletData->vecOffset %f %f %f", g_pCurrentBulletData->vecOffset.x, g_pCurrentBulletData->vecOffset.y, g_pCurrentBulletData->vecOffset.z);
                            ProjectMatrix((CVector*)&vecPosPlusOffset, &g_pCurrentBulletData->pEntity->GetMatrix(), &g_pCurrentBulletData->vecOffset);
                            //vecPosPlusOffset.x = pEntity->GetMatrix().m_up.x * g_pCurrentBulletData->vecOffset.z + pEntity->GetMatrix().m_forward.x * g_pCurrentBulletData->vecOffset.y + pEntity->GetMatrix().m_right.x * g_pCurrentBulletData->vecOffset.x + pEntity->GetMatrix().m_pos.x;
                            //vecPosPlusOffset.y = pEntity->GetMatrix().m_up.y * g_pCurrentBulletData->vecOffset.z + pEntity->GetMatrix().m_forward.y * g_pCurrentBulletData->vecOffset.y + pEntity->GetMatrix().m_right.y * g_pCurrentBulletData->vecOffset.x + pEntity->GetMatrix().m_pos.y;
                            //vecPosPlusOffset.z = pEntity->GetMatrix().m_up.z * g_pCurrentBulletData->vecOffset.z + pEntity->GetMatrix().m_forward.z * g_pCurrentBulletData->vecOffset.y + pEntity->GetMatrix().m_right.z * g_pCurrentBulletData->vecOffset.x + pEntity->GetMatrix().m_pos.z;
                        }

                        vecEnd->x = vecPosPlusOffset.x - vecOrigin->x + vecPosPlusOffset.x;
                        vecEnd->y = vecPosPlusOffset.y - vecOrigin->y + vecPosPlusOffset.y;
                        vecEnd->z = vecPosPlusOffset.z - vecOrigin->z + vecPosPlusOffset.z;
					}
				}
			}
		}

		uint32_t result = CWorld__ProcessLineOfSight(vecOrigin, vecEnd, colPoint, ppEntity, b1, b2, b3, b4, b5, b6, b7, b8);

		if (g_iLagCompensationMode == 2)
		{
			if (g_pCurrentFiredPed == pGame->FindPlayerPed()) {
				SendBulletSync(vecOrigin, vecEnd, colPoint, ppEntity);
			}
			return result;
		}

		if (g_pCurrentFiredPed)
		{
			if (g_pCurrentFiredPed != pGame->FindPlayerPed())
			{
				if (g_pCurrentBulletData)
				{
					if (g_pCurrentBulletData->pEntity == nullptr)
					{
                        CPedGTA* pLocalPed = GamePool_FindPlayerPed();
						if (*ppEntity == GamePool_FindPlayerPed() ||
                                pLocalPed->IsInVehicle() && *ppEntity == pLocalPed->pVehicle)
						{
							result = 0;
							*ppEntity = nullptr;
                            colPoint->m_vecPoint.x = 0.0f;
                            colPoint->m_vecPoint.y = 0.0f;
                            colPoint->m_vecPoint.z = 0.0f;
							return result;
						}
					}
				}
			}
			else {
				SendBulletSync(vecOrigin, vecEnd, colPoint, ppEntity);
			}
		}

		return result;
	}

	return CWorld__ProcessLineOfSight(vecOrigin, vecEnd, colPoint, ppEntity, b1, b2, b3, b4, b5, b6, b7, b8);
}
// 0.3.7
uint32_t(*CWeapon__FireSniper)(CWeapon* thiz, CPedGTA* pFiringEntity, CEntityGTA* victim, CVector* target);
uint32_t CWeapon__FireSniper_hook(CWeapon* thiz, CPedGTA* pFiringEntity, CEntityGTA* victim, CVector* target)
{
	if (pFiringEntity == GamePool_FindPlayerPed())
	{
		if (pGame)
		{
			CPlayerPed* pPlayerPed = pGame->FindPlayerPed();
			if (pPlayerPed) {
				pPlayerPed->FireInstant();
			}
		}
	}

	return true;
}
// 0.3.7
bool(*CBulletInfo_AddBullet)(CEntityGTA* creator, int weaponType, CVector pos, CVector velocity);
bool CBulletInfo_AddBullet_hook(CEntityGTA* creator, int weaponType, CVector pos, CVector velocity)
{
	velocity.x *= 50.0f;
	velocity.y *= 50.0f;
	velocity.z *= 50.0f;

	CBulletInfo_AddBullet(creator, weaponType, pos, velocity);

	// CBulletInfo::Update
	CHook::CallFunction<void>("_ZN11CBulletInfo6UpdateEv");
	return true;
}

#pragma pack(push, 1)
struct CPedDamageResponseCalculator
{
    CPedGTA* m_pDamager;
	float m_fDamageFactor;
	int m_pedPieceType;
	int m_weaponType;
};
#pragma pack(pop)
// 0.3.7
bool ComputeDamageResponse(CPedDamageResponseCalculator* calculator, CPedGTA* pPed)
{
    CPedGTA* pGamePed = GamePool_FindPlayerPed();
	bool isLocalPed = false;

	if (!pNetGame) return false;

    CPedGTA* pDamager = calculator->m_pDamager;
	if (pDamager != pGamePed && IsValidGamePed(pGamePed)) /* CCivilianPed */
		return true;

	if (pPed == pGamePed) {
		isLocalPed = true;
	}
	else if (pDamager != pGamePed) {
		return false;
	}

	CPlayerPool* pPlayerPool = pNetGame->GetPlayerPool();
	CLocalPlayer* pLocalPlayer = pPlayerPool->GetLocalPlayer();
	PLAYERID PlayerID;

	if (isLocalPed)
	{
		PlayerID = FindPlayerIDFromGtaPtr(pDamager);
		pLocalPlayer->SendTakeDamageEvent(PlayerID,
										  calculator->m_fDamageFactor,
										  calculator->m_weaponType,
										  calculator->m_pedPieceType);
	}
	else
	{
		PlayerID = FindPlayerIDFromGtaPtr(pPed);
		if (PlayerID != INVALID_PLAYER_ID)
		{
			pLocalPlayer->SendGiveDamageEvent(PlayerID,
											  calculator->m_fDamageFactor,
											  calculator->m_weaponType,
											  calculator->m_pedPieceType);
			if (pPlayerPool->GetAt(PlayerID)->IsNPC())
				return true;
		}
		else
		{
			PLAYERID ActorID = FindActorIDFromGtaPtr(pPed);
			if (ActorID != INVALID_PLAYER_ID) {
				pLocalPlayer->SendGiveDamageEvent(ActorID,
												  calculator->m_fDamageFactor,
												  calculator->m_weaponType,
												  calculator->m_pedPieceType);
				return true;
			}
		}
	}


	// :check_friendly_fire
	if (!pNetGame->m_pNetSet->bFriendlyFire)
		return false;
	uint8_t byteTeam = pPlayerPool->GetLocalPlayer()->m_byteTeam;
	if (byteTeam == NO_TEAM ||
		PlayerID == INVALID_PLAYER_ID ||
		pPlayerPool->GetAt(PlayerID)->m_byteTeam != byteTeam) {
		return false;
	}

	return true;
}

// 0.3.7
void (*CPedDamageResponseCalculator__ComputeDamageResponse)(CPedDamageResponseCalculator* thiz, CPedGTA* pPed, uintptr_t* a3, uint32_t a4);
void CPedDamageResponseCalculator__ComputeDamageResponse_hook(CPedDamageResponseCalculator* thiz, CPedGTA* pPed, uintptr_t *a3, uint32_t a4)
{
	if (thiz == nullptr || pPed == nullptr || a3 == nullptr) return;

    if (ComputeDamageResponse(thiz, pPed))
        return;

	CPedDamageResponseCalculator__ComputeDamageResponse(thiz, pPed, a3, a4);
}

void (*CRenderer_RenderEverythingBarRoads)();
void CRenderer_RenderEverythingBarRoads_hook() {

	CRenderer_RenderEverythingBarRoads();

	if (pNetGame) {
		CObjectPool* pObjectPool = pNetGame->GetObjectPool();
		if (pObjectPool) {
			for (OBJECTID i = 0; i < MAX_OBJECTS; i++) {
				CObject* pObject = pObjectPool->GetAt(i);
				if (pObject && pObject->m_bForceRender && pObject->m_pEntity) {
					if (IsValidReadPtr(pObject->m_pEntity, sizeof(void*))) {
                        // CEntity::PreRender
                        SAFE_NATIVE_CALL(CHook::CallFunction<void>("_ZN7CEntity9PreRenderEv", pObject->m_pEntity));

                        // CRenderer::RenderOneNonRoad
                        SAFE_NATIVE_CALL(((void (*)(CEntityGTA*))(g_libGTASA+ (VER_x32 ? 0x0041030C + 1:0x4F56E0)))(pObject->m_pEntity));
					}
				}
			}
		}
	}
}

#include "CFPSFix.h"
#include "ES2VertexBuffer.h"
#include "RQ_Commands.h"
#include "Pickups.h"
#include "TimeCycle.h"
#include "game/Pipelines/CustomCar/CustomCarEnvMapPipeline.h"
#include "game/Pipelines/CustomBuilding/CustomBuildingDNPipeline.h"
#include "COcclusion.h"
#include "RealTimeShadowManager.h"
#include "game/Widgets/WidgetGta.h"
#include "game/Widgets/WidgetRadar.h"

CFPSFix g_fps;

void (*ANDRunThread)(void* a1);
void ANDRunThread_hook(void* a1)
{
	g_fps.PushThread(gettid());

	ANDRunThread(a1);
}

static constexpr float ar43 = 4.0f/3.0f;
float *ms_fAspectRatio;
void (*DrawCrosshair)(uintptr_t* thiz);
void DrawCrosshair_hook(uintptr_t* thiz)
{
	float save1 = CCamera::m_f3rdPersonCHairMultX;
	CCamera::m_f3rdPersonCHairMultX = 0.530f - (*ms_fAspectRatio - ar43) * 0.01125f;

	float save2 = CCamera::m_f3rdPersonCHairMultY;
	CCamera::m_f3rdPersonCHairMultY = 0.400f + (*ms_fAspectRatio - ar43) * 0.03600f;

	DrawCrosshair(thiz);

	CCamera::m_f3rdPersonCHairMultX = save1;
	CCamera::m_f3rdPersonCHairMultY = save2;
}

CVector& (*FindPlayerSpeed)(int a1);
CVector& FindPlayerSpeed_hook(int a1)
{
	uintptr_t dwRetAddr = (uintptr_t)__builtin_return_address(0);
	dwRetAddr -= g_libGTASA;

	if(dwRetAddr == 0x43E1F6 + 1)
	{
		if(pNetGame)
		{
			CPlayerPed *pPlayerPed = pGame->FindPlayerPed();
			if(pPlayerPed &&
			   pPlayerPed->IsInVehicle() &&
			   pPlayerPed->IsAPassenger())
			{
				CVector vec = CVector(-1.0f);
				return vec;
			}
		}
	}

	return FindPlayerSpeed(a1);
}

int (*RwFrameAddChild)(int a1, int a2);
int RwFrameAddChild_hook(int a1, int a2)
{
	if(a1 == 0 || a2 == 0) return 0;
	return RwFrameAddChild(a1, a2);
}

int iLastTouchedWidgetId = -1;

int iLastReleasedWidgetId = -1;

int (*CTouchInterface__IsReleased)(int iWidgetId, int iUnk, int iEnableWidget);
int CTouchInterface__IsReleased_hook(int iWidgetId, int iUnk, int iEnableWidget)
{
	uintptr_t dwRetAddr = (uintptr_t)__builtin_return_address(0);
	dwRetAddr -= g_libGTASA;

	int iReleased = CTouchInterface__IsReleased(iWidgetId, iUnk, iEnableWidget);
	if(iReleased && iEnableWidget)
	{
		iLastReleasedWidgetId = iWidgetId;
	}

	return iReleased;
}

int (*CTextureDatabaseRuntime__GetEntry)(uintptr_t thiz, const char* a2, bool* a3);
int CTextureDatabaseRuntime__GetEntry_hook(uintptr_t thiz, const char* a2, bool* a3)
{
	if (!thiz)
	{
		return -1;
	}
	return CTextureDatabaseRuntime__GetEntry(thiz, a2, a3);
}

uintptr_t (*CTxdStore__TxdStoreFindCB)(const char *a1);
uintptr_t CTxdStore__TxdStoreFindCB_hook(const char *a1)
{
	if (!a1 || a1[0] == '\0') {
		return 0;
	}
	static char* texdbs[] = { "samp", "gta_int", "gta3" };
	for(auto &texdb : texdbs)
	{
		// TextureDatabaseRuntime::GetDatabase
		uintptr_t db_handle = ((uintptr_t (*)(const char *))(g_libGTASA + (VER_x32 ? 0x1EAC8C + 1 : 0x287AF4)))(texdb);

		// TextureDatabaseRuntime::registered
		uint32_t unk_61B8D4 = *(uint32_t*)(g_libGTASA + (VER_x32 ? 0x6BD174 + 4 : 0x850E24));
		if(unk_61B8D4)
		{
			// TextureDatabaseRuntime::registered
			uintptr_t dword_61B8D8 = *(uintptr_t*)(g_libGTASA + (VER_x32 ? 0x6BD174 + 8 : 0x850E28));

			int index = 0;
			while(*(uint32_t*)(dword_61B8D8 + 4 * index) != db_handle)
			{
				if(++index >= unk_61B8D4)
					goto GetTheTexture;
			}

			continue;
		}

		GetTheTexture:
		// TextureDatabaseRuntime::Register
		((void (*)(int))(g_libGTASA+0x1E9BC8+1))(db_handle);

		// TextureDatabaseRuntime::GetTexture
		uintptr_t tex = ((uintptr_t (*)(const char *))(g_libGTASA+0x1E9C64+1))(a1);

		// TextureDatabaseRuntime::Unregister
		((void (*)(int))(g_libGTASA+0x1E9C80+1))(db_handle);

		if(tex) return tex;
	}

	// RwTexDictionaryGetCurrent
	int current = ((int (*)(void))(g_libGTASA+0x1DBA64+1))();
	if(current)
	{
		while(true)
		{
			// RwTexDictionaryFindNamedTexture
			uintptr_t tex = ((int (*)(int, const char *))(g_libGTASA+0x1DB9B0+1))(current, a1);
			if(tex) return tex;

			// CTxdStore::GetTxdParent
			current = ((int (*)(int))(g_libGTASA+0x5D428C+1))(current);
			if(!current) return 0;
		}
	}

	return 0;
}

int (*CCustomRoadsignMgr_RenderRoadsignAtomic)(int a1, int a2);
int CCustomRoadsignMgr_RenderRoadsignAtomic_hook(int a1, int a2)
{
	if ( a1 )
		return CCustomRoadsignMgr_RenderRoadsignAtomic(a1, a2);
}

int (*_RwTextureDestroy)(int a1);
int _RwTextureDestroy_hook(int a1)
{
	int result; // r0

	if ( (unsigned int)(a1 + 1) >= 2 )
		result = _RwTextureDestroy(a1);
	else
		result = 0;
	return result;
}

int (*CPed_UpdatePosition)(CPedGTA* a1);
int CPed_UpdatePosition_hook(CPedGTA* a1)
{
	int result; // r0

	if ( GamePool_FindPlayerPed() == a1 )
		result = CPed_UpdatePosition(a1);
	return result;
}

void (*CCamera__Process)(uintptr_t thiz);
void CCamera__Process_hook(uintptr_t thiz)
{
	//if(pGame->GetCamera())
		//pGame->GetCamera()->Update();

	CCamera__Process(thiz);
}

extern CJavaWrapper* pJavaWrapper;
void (*MainMenuScreen__OnExit)();
void MainMenuScreen__OnExit_hook()
{
	pGame->bIsGameExiting = true;

	pNetGame->GetRakClient()->Disconnect(0);

	pJavaWrapper->exitGame();
}

void (*rqVertexBufferSelect)(unsigned int **result);
void rqVertexBufferSelect_hook(unsigned int **result)
{
	uint32_t buffer = *(uint32_t *)*result;
	*result += 4;
	if ( buffer )
	{
		glBindBuffer(34962, *(uint32_t *)(buffer + 8));
		*(uint32_t*)(g_libGTASA + 0x6B8AF0) = 0;
	}
	else
	{
		glBindBuffer(34962, 0);
	}
}

uintptr_t* (*rpMaterialListDeinitialize)(RpMaterialList* matList);
uintptr_t* rpMaterialListDeinitialize_hook(RpMaterialList* matList)
{
	if(!matList || !matList->materials)
		return nullptr;

	return rpMaterialListDeinitialize(matList);
}

void (*rqVertexBufferDelete)(unsigned int **result);
void rqVertexBufferDelete_hook(unsigned int **result)
{
	uint32_t* buffer = *(uint32_t **)*result;
	*result += 4;
	glDeleteBuffers(1, reinterpret_cast<const GLuint *>(buffer + 2));
	buffer[2] = 0;
	if ( buffer )
		(*(void (**)(uint32_t *))(*buffer + 4))(buffer);
}

void rotate_ped_if_local(unsigned int *a1, unsigned int *a2)
{
	if ( GamePool_FindPlayerPed() == (CPedGTA*)a2 )
		*(uint32_t *)(a2 + 0x560) = *a1;
}

void (*player_control_zelda)(unsigned int *a2, unsigned int *a3);
void player_control_zelda_hook(unsigned int *a2, unsigned int *a3)
{
	rotate_ped_if_local(a2, a3);
}

// 006778B0
int (*rxOpenGLDefaultAllInOneRenderCB)(RwResEntry* resEntry, uintptr_t object, uint8_t type, uint32_t flags);
int rxOpenGLDefaultAllInOneRenderCB_hook(RwResEntry* resEntry, uintptr_t object, uint8_t type, uint32_t flags)
{
	if (!resEntry || !flags || !object)
		return 0;

	uintptr_t objPtr = object;
	if (objPtr < 0x10000 || (objPtr & 3) != 0)
		return 0;

	uintptr_t resPtr = reinterpret_cast<uintptr_t>(resEntry);
	if (resPtr < 0x10000 || (resPtr & 3) != 0)
		return 0;

	if (rxOpenGLDefaultAllInOneRenderCB && IsValidReadPtr((void*)rxOpenGLDefaultAllInOneRenderCB, 4))
		return rxOpenGLDefaultAllInOneRenderCB(resEntry, object, type, flags);

	return 0;
}

int (*CCustomBuildingDNPipeline__CustomPipeRenderCB)(RwResEntry* resEntry, uintptr_t object, uint8_t type, uint32_t flags);
int CCustomBuildingDNPipeline__CustomPipeRenderCB_hook(RwResEntry* resEntry, uintptr_t object, uint8_t type, uint32_t flags)
{
	if (!resEntry || !flags || !object)
		return 0;

	if (CCustomBuildingDNPipeline__CustomPipeRenderCB)
		return CCustomBuildingDNPipeline__CustomPipeRenderCB(resEntry, object, type, flags);

	return 0;
}

int (*EmuShader_Select)(uintptr_t *result);
int EmuShader_Select_hook(uintptr_t *result)
{
	int result1;
	if ( *result >= 0x1000 )
		return EmuShader_Select(result);
	return 0;
}

float float_4DD9E8;
float ms_fTimeStep;
float fMagic = 50.0f / 30.0f;
void (*CTaskSimpleUseGun__SetMoveAnim)(uintptr_t *thiz, uintptr_t *a2);
void CTaskSimpleUseGun__SetMoveAnim_hook(uintptr_t *thiz, uintptr_t *a2)
{
	ms_fTimeStep = *(float*)(g_libGTASA + 0x96B500);
	float_4DD9E8 = *(float*)(g_libGTASA + 0x4DD9E8);
	float_4DD9E8 = (fMagic) * (0.1f / ms_fTimeStep);
	CTaskSimpleUseGun__SetMoveAnim(thiz, a2);
}

int (*CAnimManager_UncompressAnimation)(int result);
int CAnimManager_UncompressAnimation_hook(int result)
{
	if ( result )
		return CAnimManager_UncompressAnimation(result);
	return 0;
}

void readVehiclesAudioSettings();

void (*CVehicleModelInfo__SetupCommonData)();

void CVehicleModelInfo__SetupCommonData_hook() {
	CVehicleModelInfo__SetupCommonData();
	readVehiclesAudioSettings();
}

extern VehicleAudioPropertiesStruct VehicleAudioProperties[20000];
static uintptr_t addr_veh_audio = (uintptr_t) &VehicleAudioProperties[0];

void (*CAEVehicleAudioEntity__GetVehicleAudioSettings)(uintptr_t thiz, int16_t a2, int a3);

void CAEVehicleAudioEntity__GetVehicleAudioSettings_hook(uintptr_t dest, int16_t a2, int ID) {
	memcpy((void *) dest, &VehicleAudioProperties[(ID - 400)], sizeof(VehicleAudioPropertiesStruct));
}

void (*CRadar_ClearBlip)(uint32_t a2);
void CRadar_ClearBlip_hook(uint32_t a2)
{
	uintptr_t dwRetAddr = 0;
	GET_LR(dwRetAddr);

	//LOGI("[CRadar::ClearBlip]: %d called from 0x%X", (uint16_t)a2, dwRetAddr);

	if ( (uint16_t)a2 > 249 )
	{
		LOGI("[CRadar::ClearBlip]: Invalid blip ID (%d) called from 0x%X", (uint16_t)a2, dwRetAddr);
	}
	else
	{
		CRadar_ClearBlip(a2);
	}
}

/* =============================================================================== */

void InstallHuaweiCrashFixHooks()
{
	CHook::InstallPLT(g_libGTASA + 0x677498, (uintptr_t)rqVertexBufferSelect_hook, (uintptr_t*)&rqVertexBufferSelect);
	CHook::InstallPLT(g_libGTASA + 0x679B14, (uintptr_t)rqVertexBufferDelete_hook, (uintptr_t*)&rqVertexBufferDelete);
	//CHook::InstallPLT(g_libGTASA + 0x677B6C, (uintptr_t)rqSetAlphaTest_hook, (uintptr_t*)&rqSetAlphaTest);
}

void InstallCrashFixHooks()
{
	// some crashfixes
	CHook::InstallPLT(g_libGTASA + 0x66F5AC, (uintptr_t)CCustomRoadsignMgr_RenderRoadsignAtomic_hook, (uintptr_t*)&CCustomRoadsignMgr_RenderRoadsignAtomic);
	CHook::InstallPLT(g_libGTASA + 0x67332C, (uintptr_t)_RwTextureDestroy_hook, (uintptr_t*)&_RwTextureDestroy);
	CHook::InstallPLT(g_libGTASA + 0x671458, (uintptr_t)CPed_UpdatePosition_hook, (uintptr_t*)&CPed_UpdatePosition);
	CHook::InstallPLT(g_libGTASA + 0x675490, (uintptr_t)RwFrameAddChild_hook, (uintptr_t*)&RwFrameAddChild);
	CHook::InstallPLT(g_libGTASA + 0x672D14, (uintptr_t)CTextureDatabaseRuntime__GetEntry_hook, (uintptr_t*)&CTextureDatabaseRuntime__GetEntry);
	//CHook::InstallPLT(g_libGTASA + 0x66FBD0, (uintptr_t)RpClumpForAllAtomics_hook, (uintptr_t*)&RpClumpForAllAtomics);
	CHook::InstallPLT(g_libGTASA + 0x6730F0, (uintptr_t)rpMaterialListDeinitialize_hook, (uintptr_t*)&rpMaterialListDeinitialize);
	//CHook::InstallPLT(g_libGTASA + 0x6778B0, (uintptr_t)rxOpenGLDefaultAllInOneRenderCB_hook, (uintptr_t*)&rxOpenGLDefaultAllInOneRenderCB);
	//CHook::InstallPLT(g_libGTASA + 0x677CB4, (uintptr_t)CCustomBuildingDNPipeline__CustomPipeRenderCB_hook, (uintptr_t*)&CCustomBuildingDNPipeline__CustomPipeRenderCB);
	//CHook::InstallPLT(g_libGTASA + 0x66F9E8, (uintptr_t)EmuShader_Select_hook, (uintptr_t*)&EmuShader_Select);
	CHook::InstallPLT(g_libGTASA + 0x6750D4, (uintptr_t)CAnimManager_UncompressAnimation_hook, (uintptr_t*)&CAnimManager_UncompressAnimation);
	//CHook::InstallPLT(g_libGTASA + 0x670E1C, (uintptr_t)CStreaming__MakeSpaceFor_hook, (uintptr_t*)&CStreaming__MakeSpaceFor);
}

void InstallWeaponFireHooks()
{
	//CHook::InstallPLT(g_libGTASA + 0x6716D0, (uintptr_t)CWeapon_FireInstantHit_hook, (uintptr_t*)&CWeapon_FireInstantHit);
	//CHook::InstallPLT(g_libGTASA + 0x671F10, (uintptr_t)CWorld_ProcessLineOfSight_hook, (uintptr_t*)&CWorld_ProcessLineOfSight);
	//CHook::InstallPLT(g_libGTASA + 0x670A10, (uintptr_t)CWeapon_FireSniper_hook, (uintptr_t*)&CWeapon_FireSniper);
	//CHook::InstallPLT(g_libGTASA + 0x66EAC4, (uintptr_t)CBulletInfo_AddBullet_hook, (uintptr_t*)&CBulletInfo_AddBullet);
}

void InstallSAMPHooks()
{
	//CHook::InstallPLT(g_libGTASA + 0x677EA0, (uintptr_t)MainMenuScreen__OnExit_hook, (uintptr_t*)&MainMenuScreen__OnExit);
	// samp main loop
	//CHook::InstallPLT(g_libGTASA + 0x67589C, (uintptr_t)Render2dStuff_hook, (uintptr_t*)&Render2dStuff);
	// imgui
	//CHook::InstallPLT(g_libGTASA + 0x6710C4, (uintptr_t)Idle_hook, (uintptr_t*)&Idle);
	//CHook::InstallPLT(g_libGTASA + 0x675DE4, (uintptr_t)AND_TouchEvent_hook, (uintptr_t*)&AND_TouchEvent);
	// splashscreen
	//ARMHook::installHook(g_libGTASA + 0x43AF28, (uintptr_t)DisplayScreen_hook, (uintptr_t*)&DisplayScreen);
	// gangzones
	//CHook::InstallPLT(g_libGTASA + 0x67196C, (uintptr_t)CRadar_DrawRadarGangOverlay_hook, (uintptr_t*)&CRadar_DrawRadarGangOverlay);
	// radar
	//CHook::InstallPLT(g_libGTASA+0x675914, (uintptr_t)CRadar__SetCoordBlip_hook, (uintptr_t*)&CRadar__SetCoordBlip);
	// removebuilding
	//CHook::InstallPLT(g_libGTASA + 0x675E6C, (uintptr_t)CFileLoader__LoadObjectInstance_hook, (uintptr_t*)&CFileLoader__LoadObjectInstance);
	// obj material
	//ARMHook::installHook(g_libGTASA + 0x454EF0, (uintptr_t)CObject_Render_hook, (uintptr_t*)& CObject_Render);
	// textdraw models
	//CHook::InstallPLT(g_libGTASA + 0x66FE58, (uintptr_t)CGame_Process_hook, (uintptr_t*)& CGame_Process);
	// enter vehicle as driver
	//ARMHook::codeInject(g_libGTASA + 0x40AC28, (uintptr_t)TaskEnterVehicle_hook, 0);
    //CHook::InstallPLT(g_libGTASA+0x6733F0, (uintptr_t)TaskEnterVehicle_hook, (uintptr_t*)&TaskEnterVehicle);
	// radar color
	//CHook::InstallPLT(g_libGTASA + 0x673950, (uintptr_t)CHudColours__GetIntColour_hook, (uintptr_t*)& CHudColours__GetIntColour);
	// exit vehicle
	CHook::InstallPLT(g_libGTASA + 0x671984, (uintptr_t)CTaskComplexLeaveCar_hook, (uintptr_t*)& CTaskComplexLeaveCar);
    CHook::InstallPLT(g_libGTASA + 0x675320, (uintptr_t)CTaskComplexLeaveCar_hook, (uintptr_t*)& CTaskComplexLeaveCar);
    // attach obj to ped
	//CHook::InstallPLT(g_libGTASA + 0x675C68, (uintptr_t)CWorld_ProcessPedsAfterPreRender_Hook, (uintptr_t*)&CWorld_ProcessPedsAfterPreRender);
	// game pause
	//CHook::InstallPLT(g_libGTASA + 0x672644, (uintptr_t)CTimer_StartUserPause_hook, (uintptr_t*)&CTimer_StartUserPause);
	//CHook::InstallPLT(g_libGTASA + 0x67056C, (uintptr_t)CTimer_EndUserPause_hook, (uintptr_t*)&CTimer_EndUserPause);
	// aim
	// Crosshair Fix
	//ms_fAspectRatio = (float*)(g_libGTASA+(VER_x32 ? 0xA26A90:0xCC7F00));
	//CHook::InstallPLT(g_libGTASA + 0x672880, (uintptr_t)DrawCrosshair_hook, (uintptr_t*)&DrawCrosshair);

	// fix radar in passenger
	CHook::InstallPLT(g_libGTASA+0x671BBC, (uintptr_t)FindPlayerSpeed_hook, (uintptr_t*)&FindPlayerSpeed);

	// fix texture loading
	CHook::InstallPLT(g_libGTASA + 0x676034, (uintptr_t)CTxdStore__TxdStoreFindCB_hook, (uintptr_t*)&CTxdStore__TxdStoreFindCB);

	// interpolate camera fix
	CHook::InstallPLT(g_libGTASA + 0x6717BC, (uintptr_t)CCamera__Process_hook, (uintptr_t*)&CCamera__Process);

	// for surfing
	//CHook::InstallPLT(g_libGTASA + 0x66EAE8, (uintptr_t)CWorld_ProcessAttachedEntities_Hook, (uintptr_t*)&CWorld_ProcessAttachedEntities);

	//CHook::InstallPLT(g_libGTASA + 0x67193C, (uintptr_t)player_control_zelda_hook, (uintptr_t*)&player_control_zelda);

	//ARMHook::installHook(g_libGTASA + 0x4DD5E8, (uintptr_t)CTaskSimpleUseGun__SetMoveAnim_hook, (uintptr_t*)&CTaskSimpleUseGun__SetMoveAnim);

    // hueta ne rabotaet no pust budet (tipo ne kak v 1.08)
	CHook::InstallPLT(g_libGTASA + 0x674280, (uintptr_t) CVehicleModelInfo__SetupCommonData_hook, (uintptr_t*)&CVehicleModelInfo__SetupCommonData);
	CHook::InstallPLT(g_libGTASA + 0x06D008, (uintptr_t) CAEVehicleAudioEntity__GetVehicleAudioSettings_hook, (uintptr_t*)&CAEVehicleAudioEntity__GetVehicleAudioSettings);

	CHook::InstallPLT(g_libGTASA + 0x66FF0C, (uintptr_t)CRadar_ClearBlip_hook, (uintptr_t*)&CRadar_ClearBlip);

	// skills
	CHook::InstallPLT(g_libGTASA + 0x6749D0, (uintptr_t)CPed__GetWeaponSkill_hook, (uintptr_t*)&CPed__GetWeaponSkill);

    //InstallHuaweiCrashFixHooks();
	InstallCrashFixHooks();
	InstallWeaponFireHooks();
	HookCPad();
}

void ReadSettingFile();
void ApplyFPSPatch(uint8_t fps);
static bool file_exists_at(const std::string& fullPath) {
    FILE* f = fopen(fullPath.c_str(), "rb");
    if (f) {
        fclose(f);
        return true;
    }
    std::string lowerPath = fullPath;
    for (auto &c : lowerPath) c = tolower((unsigned char)c);
    f = fopen(lowerPath.c_str(), "rb");
    if (f) {
        fclose(f);
        return true;
    }
    std::string upperPath = fullPath;
    for (auto &c : upperPath) c = toupper((unsigned char)c);
    f = fopen(upperPath.c_str(), "rb");
    if (f) {
        fclose(f);
        return true;
    }
    return false;
}

static void DetectAndSetValidStorageRoot()
{
    if (!g_pszStorage) return;

    const char* candidates[] = {
        g_pszStorage,
        "/storage/emulated/0/Android/data/xyz.mr_mati.samp/files/",
        "/storage/emulated/0/Android/data/xyz.mr_mati.samp/",
        "/storage/emulated/0/Android/data/xyz.mr_mati.MegaCity/files/",
        "/storage/emulated/0/Android/data/xyz.mr_mati.MegaCity/",
        "/storage/emulated/0/Android/data/com.samp.mobile/files/",
        "/storage/emulated/0/Android/data/com.samp.mobile/"
    };

    for (const char* candidate : candidates) {
        if (!candidate || strlen(candidate) == 0) continue;

        std::string base = candidate;
        if (base.back() != '/') base += '/';

        if (file_exists_at(base + "TEXT/AMERICAN.GXT") ||
            file_exists_at(base + "text/american.gxt") ||
            file_exists_at(base + "Text/american.gxt") ||
            file_exists_at(base + "data/gta.dat") ||
            file_exists_at(base + "DATA/GTA.DAT") ||
            file_exists_at(base + "texdb/gta3.img") ||
            file_exists_at(base + "TEXDB/GTA3.IMG") ||
            file_exists_at(base + "SAMP/settings.ini") ||
            file_exists_at(base + "SAMP/main.scm"))
        {
            FLog("Detected valid game storage root: %s", base.c_str());
            strcpy(g_pszStorage, base.c_str());
            return;
        }
    }

    FLog("Storage root default fallback: %s", g_pszStorage);
}

void (*NvUtilInit)();
void NvUtilInit_hook()
{
    FLog("NvUtilInit");

    NvUtilInit();

    g_pszStorage = (char*)(g_libGTASA + (VER_x32 ? 0x6D687C : 0x8B46A8)); // StorageRootBuffer

    DetectAndSetValidStorageRoot();

    ReadSettingFile();

    ApplyFPSPatch(60);
}

struct stFile
{
    int isFileExist;
    FILE *f;
};

char lastFile[123];

static FILE* try_fopen_fallbacks(const char* primaryPath, const char* relativePath)
{
    FILE* f = fopen(primaryPath, "rb");
    if (f) return f;

    if (!relativePath) return nullptr;

    std::string lowerRel = relativePath;
    for (auto &c : lowerRel) c = tolower((unsigned char)c);

    std::string upperRel = relativePath;
    for (auto &c : upperRel) c = toupper((unsigned char)c);

    const char* rootCandidates[] = {
        g_pszStorage,
        "/storage/emulated/0/Android/data/xyz.mr_mati.samp/files/",
        "/storage/emulated/0/Android/data/xyz.mr_mati.samp/",
        "/storage/emulated/0/Android/data/xyz.mr_mati.MegaCity/files/",
        "/storage/emulated/0/Android/data/xyz.mr_mati.MegaCity/",
        "/storage/emulated/0/Android/data/com.samp.mobile/files/",
        "/storage/emulated/0/Android/data/com.samp.mobile/"
    };

    for (const char* root : rootCandidates) {
        if (!root || strlen(root) == 0) continue;

        std::string base = root;
        if (base.back() != '/') base += '/';

        std::string pExact = base + relativePath;
        f = fopen(pExact.c_str(), "rb");
        if (f) return f;

        std::string pLower = base + lowerRel;
        f = fopen(pLower.c_str(), "rb");
        if (f) return f;

        std::string pUpper = base + upperRel;
        f = fopen(pUpper.c_str(), "rb");
        if (f) return f;
    }

    return nullptr;
}

stFile* NvFOpen(const char* r0, const char* r1, int r2, int r3)
{
    strcpy(lastFile, r1);

    char cleanRelPath[256];
    strncpy(cleanRelPath, r1, sizeof(cleanRelPath) - 1);
    cleanRelPath[sizeof(cleanRelPath) - 1] = '\0';
    for (char* p = cleanRelPath; *p; ++p) {
        if (*p == '\\') *p = '/';
    }

    static char path[255]{};
    memset(path, 0, sizeof(path));

    sprintf(path, "%s%s", g_pszStorage, cleanRelPath);

    // ----------------------------
    if(!strncasecmp(cleanRelPath, "SAMP/samp.ide", 13) || !strncasecmp(cleanRelPath, "SAMP/SAMP.ide", 13))
    {
        sprintf(path, "%sSAMP/SAMP.ide", g_pszStorage);
        FLog("Loading SAMP.ide..");
    }
    // ----------------------------
    if(strlen(cleanRelPath) >= 10 && !strcasecmp(cleanRelPath + strlen(cleanRelPath) - 10, "mainV1.scm"))
    {
        sprintf(path, "%sSAMP/main.scm", g_pszStorage);
        FLog("Loading %s", path);
    }
    // ----------------------------
    if(strlen(cleanRelPath) >= 12 && !strcasecmp(cleanRelPath + strlen(cleanRelPath) - 12, "SCRIPTV1.IMG"))
    {
        sprintf(path, "%sSAMP/script.img", g_pszStorage);
        FLog("Loading script.img..");
    }
    // ----------------------------
    if(!strcasecmp(cleanRelPath, "DATA/PEDS.IDE") || !strcasecmp(cleanRelPath, "SAMP/peds.ide"))
    {
        sprintf(path, "%sSAMP/peds.ide", g_pszStorage);
        FLog("Loading peds.ide..");
    }
    // ----------------------------
    if(!strcasecmp(cleanRelPath, "DATA/VEHICLES.IDE") || !strcasecmp(cleanRelPath, "SAMP/vehicles.ide"))
    {
        sprintf(path, "%sSAMP/vehicles.ide", g_pszStorage);
        FLog("Loading vehicles.ide..");
    }

    if (!strcasecmp(cleanRelPath, "DATA/GTA.DAT") || !strcasecmp(cleanRelPath, "SAMP/gta.dat"))
    {
        sprintf(path, "%sSAMP/gta.dat", g_pszStorage);
        FLog("Loading gta.dat..");
    }

    if (!strncmp(r1, "DATA/HANDLING.CFG", 17))
    {
        sprintf(path, "%sSAMP/handling.cfg", g_pszStorage);
        FLog("Loading handling.cfg..");
    }

    if (!strncmp(r1, "DATA/WEAPON.DAT", 15))
    {
        sprintf(path, "%sSAMP/weapon.dat", g_pszStorage);
        FLog("Loading weapon.dat..");
    }

    if (!strncmp(r1, "DATA/FONTS.DAT", 15))
    {
        sprintf(path, "%sdata/fonts.dat", g_pszStorage);
        FLog("Loading fonts.dat..");
    }

    if (!strncmp(r1, "DATA/PEDSTATS.DAT", 15))
    {
        sprintf(path, "%sdata/pedstats.dat", g_pszStorage);
        FLog("Loading pedstats.dat..");
    }

    if (!strncmp(r1, "DATA/TIMECYC.DAT", 15))
    {
        sprintf(path, "%sdata/timecyc.dat", g_pszStorage);
        FLog("Loading timecyc.dat..");
    }

    if (!strncmp(r1, "DATA/POPCYCLE.DAT", 15))
    {
        sprintf(path, "%sdata/popcycle.dat", g_pszStorage);
        FLog("Loading popcycle.dat..");
    }

    if (!strncasecmp(r1, "TEXT/AMERICAN.GXT", 17) || !strncasecmp(r1, "text/american.gxt", 17))
    {
        FILE* fTxt = try_fopen_fallbacks(path, "text/american.gxt");
        if (!fTxt) fTxt = try_fopen_fallbacks(path, "TEXT/AMERICAN.GXT");
        if (fTxt) {
#if VER_x32
            auto *stT = (stFile*)malloc(8);
#else
            auto *stT = (stFile*)malloc(0x10);
#endif
            stT->isFileExist = true;
            stT->f = fTxt;
            return stT;
        }
    }

    if (!strncasecmp(r1, "MODELS/PARTICLE.TXD", 19) || !strncasecmp(r1, "TEXDB/PARTICLE/PARTICLE.TXD", 27))
    {
        FILE* fP = try_fopen_fallbacks(path, "models/particle.txd");
        if (!fP) fP = try_fopen_fallbacks(path, "texdb/particle/particle.txd");
        if (!fP) fP = try_fopen_fallbacks(path, "texdb/particle.txd");
        if (!fP) fP = try_fopen_fallbacks(path, "SAMP/particle.txd");
        if (fP) {
#if VER_x32
            auto *stP = (stFile*)malloc(8);
#else
            auto *stP = (stFile*)malloc(0x10);
#endif
            stP->isFileExist = true;
            stP->f = fP;
            return stP;
        }
    }

#if VER_x32
    auto *st = (stFile*)malloc(8);
#else
    auto *st = (stFile*)malloc(0x10);
#endif
    st->isFileExist = false;

    FILE *f = try_fopen_fallbacks(path, r1);

    if(f)
    {
        st->isFileExist = true;
        st->f = f;
        return st;
    }
    else
    {
        FLog("NVFOpen hook | Error: file not found (%s)", path);
        free(st);
        return nullptr;
    }
}

bool g_bPlaySAMP = false;

void MainMenu_OnStartSAMP()
{
    if(g_bPlaySAMP) return;

    //InitInMenu();
    pGame->StartGame();

    // StartGameScreen::OnNewGameCheck()
    (( void (*)())(g_libGTASA + (VER_x32 ? 0x002A7270 + 1 : 0x365EA0)))();

    g_bPlaySAMP = true;
}

unsigned int (*MainMenuScreen__Update)(uintptr_t thiz, float a2);
unsigned int MainMenuScreen__Update_hook(uintptr_t thiz, float a2)
{
    unsigned int ret = MainMenuScreen__Update(thiz, a2);
    MainMenu_OnStartSAMP();
    return ret;
}

void (*StartGameScreen__OnNewGameCheck)();
void StartGameScreen__OnNewGameCheck_hook()
{
    // отключить кнопку начать игру
    if(g_bPlaySAMP)
        return;

    StartGameScreen__OnNewGameCheck();
}

void (*CTaskSimpleUseGun__RemoveStanceAnims)(uintptr* thiz, void* ped, float a3);
void CTaskSimpleUseGun__RemoveStanceAnims_hook(uintptr* thiz, void* ped, float a3)
{
    if(!thiz)
        return;

    uintptr* m_pAnim = (uintptr*)(thiz + 0x2c);
    if(m_pAnim) {
        if (!((uintptr *)(m_pAnim + 0x14)))
            return;
    }
    CTaskSimpleUseGun__RemoveStanceAnims(thiz, ped, a3);
}

int (*CCollision__ProcessVerticalLine)(float *a1, float *a2, int a3, int a4, int *a5, int a6, int a7, int a8);
int CCollision__ProcessVerticalLine_hook(float *a1, float *a2, int a3, int a4, int *a5, int a6, int a7, int a8)
{
    int result; // r0

    if (a3)
        result = CCollision__ProcessVerticalLine(a1, a2, a3, a4, a5, a6, a7, a8);
    else
        result = 0;
    return result;
}

int(*CUpsideDownCarCheck__IsCarUpsideDown)(int, int);
int CUpsideDownCarCheck__IsCarUpsideDown_hook(int a1, int a2)
{
    /* Passengers leave the vehicle out of fear if it overturns */

//	if (*(uintptr_t*)(a2 + 20))
//	{
//		return CUpsideDownCarCheck__IsCarUpsideDown(a1, a2);
//	}
    return 0;
}

int (*CTaskSimpleGetUp__ProcessPed)(uintptr_t* thiz, CPedGTA* ped);
int CTaskSimpleGetUp__ProcessPed_hook(uintptr_t* thiz, CPedGTA* ped)
{
    //return false;
    if(!ped)return 0;
    int res = 0;
    try {
        res = CTaskSimpleGetUp__ProcessPed(thiz, ped);
    }
    catch(...) {
        return 0;
    }

    return res;
}

int64 getmip()
{
    return 1;
}

uint64_t* RQCommand_rqSetAlphaTest(uint64_t *result)
{
    *result += 8;
    return result;
}

int64 GetInputType(void)
{
    return 0LL;
}

int(*CAnimBlendNode__FindKeyFrame)(int, float, int, int);
int CAnimBlendNode__FindKeyFrame_hook(int a1, float a2, int a3, int a4)
{
    if (*(uintptr_t*)(a1 + 16))
    {
        return CAnimBlendNode__FindKeyFrame(a1, a2, a3, a4);
    }
    else return 0;
}

RwFrame* CClumpModelInfo_GetFrameFromId_Post(RwFrame* pFrameResult, RpClump* pClump, int id)
{
    if (pFrameResult)
        return pFrameResult;

    uintptr_t calledFrom = (uintptr_t)__builtin_return_address(0);
    calledFrom -= g_libGTASA;

    if (calledFrom == 0x00515708                // CVehicle::SetWindowOpenFlag
        || calledFrom == 0x00515730             // CVehicle::ClearWindowOpenFlag
        || calledFrom == 0x00338698             // CVehicleModelInfo::GetOriginalCompPosition
        || calledFrom == 0x00338B2C)            // CVehicleModelInfo::CreateInstance
        return nullptr;

    for (uint i = 2; i < 40; i++)
    {
        RwFrame* pNewFrameResult = nullptr;
        uint     uiNewId = id + (i / 2) * ((i & 1) ? -1 : 1);

        pNewFrameResult = ((RwFrame * (*)(RpClump * pClump, int id))(g_libGTASA + (VER_2_1 ? 0x003856D0 : 0x00335CC0) + 1))(pClump, i);

        if (pNewFrameResult)
        {
            return pNewFrameResult;
        }
    }

    return nullptr;
}
RwFrame* (*CClumpModelInfo_GetFrameFromId)(RpClump*, int);
RwFrame* CClumpModelInfo_GetFrameFromId_hook(RpClump* a1, int a2)
{
    return CClumpModelInfo_GetFrameFromId_Post(CClumpModelInfo_GetFrameFromId(a1, a2), a1, a2);
}

void (*FxEmitterBP_c__Render)(uintptr_t* a1, int a2, int a3, float a4, char a5);
void FxEmitterBP_c__Render_hook(uintptr_t* a1, int a2, int a3, float a4, char a5)
{
    if(!a1 || !a2) return;
    uintptr_t* temp = *((uintptr_t**)a1 + 3);
    if (!temp)
    {
        return;
    }
    FxEmitterBP_c__Render(a1, a2, a3, a4, a5);
}

bool (*RwResourcesFreeResEntry)(void* entry);
bool RwResourcesFreeResEntry_hook(void* entry)
{
    bool result;
    if (entry) result = RwResourcesFreeResEntry(entry);
    else result = false;
    return result;
}



int (*OS_FileRead)(OSFile a1, void *buffer, int numBytes);
int OS_FileRead_hook(OSFile a1, void *buffer, int numBytes)
{
    if (!a1 || !buffer || numBytes == 0) return 0;
    return OS_FileRead(a1, buffer, numBytes);
}

void (*RLEDecompress)(uint8_t* pDest, uint32_t uiDestSize, uint8_t const* pSrc, uint32_t uiSegSize, uint32_t uiEscape);
void RLEDecompress_hook(uint8_t* pDest, uint32_t uiDestSize, const uint8_t* pSrc, uint32_t uiSegSize, uint32_t uiEscape) {
    if (!pDest || !pSrc || uiDestSize == 0 || uiSegSize == 0) return;
    if (RLEDecompress && IsValidReadPtr((void*)RLEDecompress, 4)) {
        RLEDecompress(pDest, uiDestSize, pSrc, uiSegSize, uiEscape);
    }
}

void (*CGame_Process)();
void CGame_Process_hook()
{
    if(pGame->bIsGameExiting)return;

    CGame_Process();

    if (pNetGame)
    {
        if(pGame && pGame->FindPlayerPed() && pUI && pUI->buttonpanel() && pUI->buttonpanel()->m_bH)
        {
            if(pGame->FindPlayerPed()->IsInVehicle())
            {
                pUI->buttonpanel()->m_bH->setCaption("D/B");
            }
            else
                pUI->buttonpanel()->m_bH->setCaption("H");
        }

        CObjectPool* pObjectPool = pNetGame->GetObjectPool();
        if (pObjectPool) {
            pObjectPool->Process();
            pObjectPool->ProcessMaterialText();
        }

        CTextDrawPool* pTextDrawPool = pNetGame->GetTextDrawPool();
        if (pTextDrawPool) {
            pTextDrawPool->SnapshotProcess();
        }
    }
}

float (*CDraw__SetFOV)(float thiz, float a2);
float CDraw__SetFOV_hook(float thiz, float a2)
{
    float tmp = (float)((float)((float)(*(float *)&*(float *)(g_libGTASA + (VER_x32 ? 0x00A26A90 : 0xCC7F00)) - 1.3333) * 11.0) / 0.44444) + thiz;
    if(tmp > 100) tmp = 100.0;
    *(float *)(g_libGTASA + (VER_x32 ? 0x006B1CB8 : 0x88E6BC)) = tmp;
    return thiz;
}



void(*CStreaming__Init2)();
void CStreaming__Init2_hook()
{
    CStreaming__Init2();
    *(uint32_t*)(g_libGTASA+(VER_x32 ? 0x00685FA0:0x85EBD8)) = 536870912;
}

int(*mpg123_param)(void* mh, int key, long val, int ZERO, double fval);
int mpg123_param_hook(void* mh, int key, long val, int ZERO, double fval)
{
    // 0x2000 = MPG123_SKIP_ID3V2
    // 0x200  = MPG123_FUZZY
    // 0x100  = MPG123_SEEKBUFFER
    // 0x40   = MPG123_GAPLESS
    return mpg123_param(mh, key, val | (0x2000 | 0x200 | 0x100 | 0x40), ZERO, fval);
}

#include "Widgets/TouchInterface.h"
void InjectHooks()
{
    FLog("InjectHooks");
    CHook::Write(g_libGTASA + (VER_x32 ? 0x678954 : 0x84F2D0), &Scene);

#if !VER_x32 // mb all.. wtf crash x64?
    CHook::RET("_ZN11CPlayerInfo14LoadPlayerSkinEv");
    CHook::RET("_ZN11CPopulation10InitialiseEv");
#endif
    CCustomCarEnvMapPipeline::InjectHooks();
    CCamera::InjectHooks(); //
    CReferences::InjectHooks(); //
    CModelInfo::injectHooks(); //
    CTimer::InjectHooks(); //
    //cTransmission::InjectHooks(); //
    CAnimBlendAssociation::InjectHooks(); //
    //cHandlingDataMgr::InjectHooks(); //
    CPools::InjectHooks(); //
    CVehicleGTA::InjectHooks(); //
    CMatrixLink::InjectHooks(); //
    CMatrixLinkList::InjectHooks(); //
    CStreaming::InjectHooks();
    CPlaceable::InjectHooks(); //
    CMatrix::InjectHooks(); //
    CCollision::InjectHooks(); //
    CColModel::InjectHooks();
    //CIdleCam::InjectHooks(); //
    CTouchInterface::InjectHooks(); //
    CWidgetGta::InjectHooks();
    CEntityGTA::InjectHooks(); //
    CPhysical::InjectHooks(); //
    CAnimManager::InjectHooks(); //
    //CCarEnterExit::InjectHooks();
    CPlayerPedGta::InjectHooks(); //
    CTaskManager::InjectHooks(); //
    //CPedIntelligence::InjectHooks(); //
    CWorld::InjectHooks(); //
    CGame::InjectHooks();
    ES2VertexBuffer::InjectHooks();
    CRQ_Commands::InjectHooks();
    CTxdStore::InjectHooks();
    CVisibilityPlugins::InjectHooks();
    //CAdjustableHUD::InjectHooks();

    // new
    //CClouds::InjectHooks();
    //CWeather::InjectHooks();
    //RenderBuffer::InjectHooks();
    CTimeCycle::InjectHooks();
    CCoronas::InjectHooks();
    //CDraw::InjectHooks();
    //CClock::InjectHooks();
    //CBirds::Init();
    CVehicleModelInfo::InjectHooks();
    //CPathFind::InjectHooks();
    CSprite2d::InjectHooks();
    //CFileLoader::InjectHooks();
    //CShadows::InjectHooks();
    CPickups::InjectHooks();
    CRenderer::InjectHooks();
    CStreamingInfo::InjectHooks();
    TextureDatabase::InjectHooks();
    TextureDatabaseEntry::InjectHooks();
    TextureDatabaseRuntime::InjectHooks();
    CCustomBuildingDNPipeline::InjectHooks();
    CWidgetRadar::InjectHooks();
    CHook::RET("_ZN4CHud9DrawRadarEv");

    //CRealTimeShadowManager::InjectHooks();
    CHook::Write(g_libGTASA+(VER_x32 ? 0xA41140 : 0xCE3EE8), &COcclusion::aOccluders);
    CHook::Write(g_libGTASA+(VER_x32 ? 0xA45790:0xCE8538), &COcclusion::NumOccludersOnMap);
}

void InstallUrezHooks()
{
    CHook::UnFuck(g_libGTASA + (VER_x32 ? 0x1E87A0 : 0x714003 ));
    *(char*)(g_libGTASA + (VER_x32 ? 0x1E87A0 : 0x714003 ) + 12) = 'd';
    *(char*)(g_libGTASA + (VER_x32 ? 0x1E87A0 : 0x714003 ) + 13) = 'x';
    *(char*)(g_libGTASA + (VER_x32 ? 0x1E87A0 : 0x714003 ) + 14) = 't';

    CHook::UnFuck(g_libGTASA + (VER_x32 ? 0x1E8C04 : 0x71406F));
    *(char*)(g_libGTASA + (VER_x32 ? 0x1E8C04 : 0x71406F) + 12) = 'd';
    *(char*)(g_libGTASA + (VER_x32 ? 0x1E8C04 : 0x71406F) + 13) = 'x';
    *(char*)(g_libGTASA + (VER_x32 ? 0x1E8C04 : 0x71406F) + 14) = 't';
}

// ============================================================================
// Virtual File System (VFS) & On-The-Fly Asset Decryption (C++ Layer)
// ============================================================================

static std::unordered_set<void*> g_vfsAllocatedBuffers;
static std::unordered_map<void*, RwStreamMemory*> g_vfsAllocatedMemStreams;
static std::unordered_map<int32_t, void*> g_vfsCustomModelBuffers;
static std::recursive_mutex g_vfsMutex;

#include <unordered_map>
static std::unordered_map<std::string, std::string> g_vfsModFileCache;
static std::recursive_mutex g_vfsCacheMutex;
static bool g_vfsCacheInitialized = false;

// 16-byte Secret Cipher Key (Matching Python Admin Encryptor)
static const uint8_t VFS_CIPHER_KEY[] = {
    0x53, 0x41, 0x4D, 0x50, 0x5F, 0x53, 0x45, 0x43,
    0x55, 0x52, 0x45, 0x5F, 0x4B, 0x45, 0x59, 0x32
};
static const size_t VFS_CIPHER_KEY_LEN = sizeof(VFS_CIPHER_KEY);

// Fast rolling XOR decryption
static void DecryptVFSBuffer(uint8_t* buffer, size_t size) {
    if (!buffer || size == 0) return;
    for (size_t i = 0; i < size; ++i) {
        buffer[i] ^= VFS_CIPHER_KEY[i % VFS_CIPHER_KEY_LEN] ^ static_cast<uint8_t>(i & 0xFF);
    }
}

// Validate RenderWare / Asset Chunk Header ID
static bool IsValidRenderWareBuffer(const uint8_t* buffer, size_t size) {
    if (!buffer || size < 12) return false;
    uint32_t chunkType = *reinterpret_cast<const uint32_t*>(buffer);
    // RenderWare Chunks: 0x0001..0x003A
    if (chunkType >= 0x0001 && chunkType <= 0x003A) return true;
    // IFP Animation headers ("ANPK" / "ANIM")
    if (chunkType == 0x4B504E41 || chunkType == 0x4D494E41) return true;
    // COL Collision headers ("COL\x01", "COL\x02", "COL\x03", "COL\x04")
    if (chunkType == 0x014C4F43 || chunkType == 0x024C4F43 || chunkType == 0x034C4F43 || chunkType == 0x044C4F43) return true;
    return false;
}

// Smart prepare buffer: Auto-detects whether buffer is unencrypted plain asset OR encrypted asset!
bool SmartPrepareVFSBuffer(uint8_t* buffer, size_t size) {
    if (!buffer || size < 12) return false;

    // 1. If already valid unencrypted RenderWare stream, use directly!
    if (IsValidRenderWareBuffer(buffer, size)) {
        return true;
    }

    // 2. Try XOR decryption
    DecryptVFSBuffer(buffer, size);

    // 3. Check if valid after decryption
    if (IsValidRenderWareBuffer(buffer, size)) {
        return true;
    }

    // 4. If decryption didn't produce a recognized header, restore buffer to original plain state!
    DecryptVFSBuffer(buffer, size);

    // Return false so non-RW files fall back safely without corrupting memory
    return false;
}

static std::string ExtractBaseFileName(const char* fullPath) {
    if (!fullPath) return "";
    std::string path(fullPath);
    std::replace(path.begin(), path.end(), '\\', '/');
    size_t pos = path.find_last_of('/');
    if (pos != std::string::npos) {
        path = path.substr(pos + 1);
    }
    return path;
}

static void GetCustomModsSearchDirs(std::vector<std::string>& searchDirs) {
    searchDirs.clear();
    if (!g_pszStorage || g_pszStorage[0] == '\0') return;
    std::string baseStorage = g_pszStorage;
    if (baseStorage.back() != '/') baseStorage += '/';
    searchDirs.push_back(baseStorage + "custom_mods/");
    searchDirs.push_back(baseStorage + "SAMP/custom_mods/");
}

static void UpdateCustomModsCdSizes();

void RefreshVFSModFileCache() {
    std::lock_guard<std::recursive_mutex> lock(g_vfsCacheMutex);
    g_vfsModFileCache.clear();

    std::vector<std::string> searchDirs;
    GetCustomModsSearchDirs(searchDirs);

    for (const auto& modsDir : searchDirs) {
        DIR* dir = opendir(modsDir.c_str());
        if (!dir) continue;

        struct dirent* entry;
        while ((entry = readdir(dir)) != nullptr) {
            std::string fileName = entry->d_name;
            if (fileName.empty() || fileName[0] == '.') continue;

            std::string lowerName = fileName;
            std::transform(lowerName.begin(), lowerName.end(), lowerName.begin(), ::tolower);
            g_vfsModFileCache[lowerName] = modsDir + fileName;
            FLog("VFS: Indexed mod file in custom_mods: %s -> %s", lowerName.c_str(), (modsDir + fileName).c_str());
        }
        closedir(dir);
    }

    g_vfsCacheInitialized = true;
    UpdateCustomModsCdSizes();
}

FILE* OpenCustomModFile(const std::string& fileName, std::string& outPath) {
    if (!g_vfsCacheInitialized) {
        RefreshVFSModFileCache();
    }

    std::string lowerName = fileName;
    std::transform(lowerName.begin(), lowerName.end(), lowerName.begin(), ::tolower);

    std::string targetPath;
    {
        std::lock_guard<std::recursive_mutex> lock(g_vfsCacheMutex);
        auto it = g_vfsModFileCache.find(lowerName);
        if (it != g_vfsModFileCache.end()) {
            targetPath = it->second;
        }
    }

    if (targetPath.empty()) {
        return nullptr;
    }

    FILE* f = fopen(targetPath.c_str(), "rb");
    if (f) {
        outPath = targetPath;
        return f;
    }

    return nullptr;
}

RwStream* (*RwStreamOpen_orig)(RwStreamType type, RwStreamAccessType accessType, const void* data) = nullptr;
RwBool (*RwStreamClose_orig)(RwStream* stream, void* data) = nullptr;

RwStream* RwStreamOpen_hook(RwStreamType type, RwStreamAccessType accessType, const void* data) {
    if (!RwStreamOpen_orig) return nullptr;

    if (type == rwSTREAMFILENAME && accessType == rwSTREAMREAD && data != nullptr) {
        try {
            const char* fileName = static_cast<const char*>(data);
            std::string baseName = ExtractBaseFileName(fileName);

            if (!baseName.empty()) {
                std::string resolvedPath;
                FILE* f = OpenCustomModFile(baseName, resolvedPath);

                if (f) {
                    fseek(f, 0, SEEK_END);
                    size_t fileSize = ftell(f);
                    fseek(f, 0, SEEK_SET);

                    if (fileSize > 0 && fileSize < 256 * 1024 * 1024) {
                        uint8_t* encBuf = static_cast<uint8_t*>(malloc(fileSize));
                        if (encBuf) {
                            size_t bytesRead = fread(encBuf, 1, fileSize, f);
                            fclose(f);

                            if (bytesRead == fileSize) {
                                if (!SmartPrepareVFSBuffer(encBuf, fileSize)) {
                                    FLog("VFS: Warning: Invalid/Corrupted RenderWare header in %s. Falling back.", resolvedPath.c_str());
                                    free(encBuf);
                                    return RwStreamOpen_orig(type, accessType, data);
                                }

                                RwStreamMemory* memStream = new RwStreamMemory();
                                memStream->position = 0;
                                memStream->nSize = static_cast<RwUInt32>(fileSize);
                                memStream->memBlock = encBuf;

                                {
                                    std::lock_guard<std::recursive_mutex> lock(g_vfsMutex);
                                    g_vfsAllocatedBuffers.insert(encBuf);
                                    g_vfsAllocatedMemStreams[encBuf] = memStream;
                                }

                                FLog("VFS: Successfully loaded in-memory stream: %s (%zu bytes)", resolvedPath.c_str(), fileSize);
                                RwStream* streamRes = RwStreamOpen_orig(rwSTREAMMEMORY, rwSTREAMREAD, memStream);
                                if (!streamRes) {
                                    FLog("VFS: Error: Failed to open memory stream for %s. Falling back.", resolvedPath.c_str());
                                    {
                                        std::lock_guard<std::recursive_mutex> lock(g_vfsMutex);
                                        g_vfsAllocatedBuffers.erase(encBuf);
                                        g_vfsAllocatedMemStreams.erase(encBuf);
                                    }
                                    delete memStream;
                                    free(encBuf);
                                    return RwStreamOpen_orig(type, accessType, data);
                                }
                                return streamRes;
                            } else {
                                free(encBuf);
                            }
                        } else {
                            fclose(f);
                        }
                    } else {
                        fclose(f);
                    }
                }
            }
        } catch (...) {
            FLog("VFS: Exception caught in RwStreamOpen_hook. Falling back.");
        }
    }

    return RwStreamOpen_orig(type, accessType, data);
}

RwBool RwStreamClose_hook(RwStream* stream, void* data) {
    if (!RwStreamClose_orig) return false;

    if (stream != nullptr && stream->type == rwSTREAMMEMORY) {
        try {
            void* memBlock = stream->Type.memory.memBlock;
            if (memBlock != nullptr) {
                bool isVfsBuffer = false;
                RwStreamMemory* memStreamToDelete = nullptr;
                {
                    std::lock_guard<std::recursive_mutex> lock(g_vfsMutex);
                    auto it = g_vfsAllocatedBuffers.find(memBlock);
                    if (it != g_vfsAllocatedBuffers.end()) {
                        isVfsBuffer = true;
                        g_vfsAllocatedBuffers.erase(it);
                    }
                    auto itMem = g_vfsAllocatedMemStreams.find(memBlock);
                    if (itMem != g_vfsAllocatedMemStreams.end()) {
                        memStreamToDelete = itMem->second;
                        g_vfsAllocatedMemStreams.erase(itMem);
                    }
                }

                RwBool res = RwStreamClose_orig(stream, data);
                if (isVfsBuffer) {
                    free(memBlock);
                }
                if (memStreamToDelete) {
                    delete memStreamToDelete;
                }
                return res;
            }
        } catch (...) {
            FLog("VFS: Exception caught in RwStreamClose_hook.");
        }
    }
    return RwStreamClose_orig(stream, data);
}

static const char* GetVehicleModelName(int modelId) {
    static const char* const s_VehicleNames[] = {
        "landstal", "bravura", "buffalo", "linerun", "peren", "sentinel", "dumper", "firetruk", "trash", "stretch",
        "manana", "infernus", "voodoo", "pony", "mule", "cheetah", "ambulan", "leviathn", "moonbeam", "esperant",
        "taxi", "washing", "bobcat", "mrwhoop", "bfinject", "hunter", "premier", "enforcer", "securica", "banshee",
        "predator", "bus", "rhino", "barracks", "hotknife", "artict1", "previon", "coach", "cabbie", "stallion",
        "rumpo", "rcbandit", "romero", "packer", "monster", "admiral", "squalo", "seaspar", "pizzaboy", "tram",
        "artict2", "turismo", "speeder", "reefer", "tropic", "flatbed", "yankee", "caddy", "solair", "topfun",
        "skimmer", "pcj600", "faggio", "freeway", "rcbaron", "rcraider", "glendale", "oceanic", "sanchez", "sparrow",
        "patriot", "quad", "coastg", "dinghy", "hermes", "sabre", "rustler", "zr350", "walton", "regina",
        "comet", "bmx", "burrito", "camper", "marquis", "baggage", "dozer", "maverick", "vcnmav", "rancher",
        "fbiranch", "virgo", "greenwoo", "jetmax", "hotring", "sandking", "blistac", "polmav", "boxville", "benson",
        "mesa", "rcgobl", "hotrina", "hotrinb", "bloodra", "rnchlure", "supergt", "elegant", "journey", "bike",
        "mountain", "beagle", "cropdust", "stunt", "tanker", "roadtrain", "nebula", "majestic", "buccaneer", "shamal",
        "hydra", "fcr900", "nrg500", "copbike", "cement", "towtruck", "fortune", "cadrona", "fbitruck", "willard",
        "forktree", "tractor", "combine", "feltzer", "remingtn", "slamvan", "blade", "freight", "streak", "vortex",
        "vincent", "bullet", "clover", "sadler", "firela", "hustler", "intruder", "primo", "cargobob", "tampa",
        "sunrise", "merit", "utility", "nevada", "yosemite", "windsor", "monstera", "monsterb", "uranus", "jester",
        "sultan", "stratum", "elegy", "raindanc", "rctiger", "flash", "tahoma", "savanna", "mef", "freiflat",
        "streakc", "kart", "mower", "dune", "sweeper", "broadway", "tornado", "at400", "dft30", "huntley",
        "stafford", "bf400", "newsvan", "tug", "petrotr", "emperor", "wayfarer", "euro", "hotdog", "club",
        "freibox", "artict3", "androm", "dodo", "rccam", "launch", "copcarls", "copcarsf", "copcarvg", "fbitruck",
        "picador", "swatvan", "alpha", "phoenix", "glenshit", "sadlshit", "bagboxa", "bagboxb", "tugstair", "boxburg",
        "farmtr1", "utiltrtr"
    };

    if (modelId >= 400 && modelId <= 611) {
        return s_VehicleNames[modelId - 400];
    }
    return nullptr;
}

static void UpdateCustomModsCdSizes() {
    if (!CStreamingInfo::ms_pArrayBase) return;

    std::vector<std::string> searchDirs;
    GetCustomModsSearchDirs(searchDirs);

    for (const auto& modsDir : searchDirs) {
        DIR* dir = opendir(modsDir.c_str());
        if (!dir) continue;

        struct dirent* entry;
        while ((entry = readdir(dir)) != nullptr) {
            std::string fileName = entry->d_name;
            if (fileName.empty() || fileName[0] == '.') continue;
            std::string lowerName = fileName;
            std::transform(lowerName.begin(), lowerName.end(), lowerName.begin(), ::tolower);

            std::string fullPath = modsDir + fileName;
            FILE* f = fopen(fullPath.c_str(), "rb");
            if (!f) continue;

            fseek(f, 0, SEEK_END);
            size_t fileSize = ftell(f);
            fclose(f);

            if (fileSize == 0 || fileSize >= 256 * 1024 * 1024) continue;
            uint32_t neededSectors = static_cast<uint32_t>((fileSize + 2047) / 2048);

            // If .dff
            if (lowerName.size() > 4 && lowerName.substr(lowerName.size() - 4) == ".dff") {
                std::string baseName = lowerName.substr(0, lowerName.size() - 4);
                int foundModelId = -1;

                // 1. Check numeric model ID (e.g. "18888.dff")
                try {
                    int id = std::stoi(baseName);
                    if (id >= 0 && id < TOTAL_DFF_MODEL_IDS) {
                        foundModelId = id;
                    }
                } catch (...) {}

                // 2. Check vehicles (400..611)
                if (foundModelId == -1) {
                    for (int vId = 400; vId <= 611; ++vId) {
                        const char* vName = GetVehicleModelName(vId);
                        if (vName && baseName == vName) {
                            foundModelId = vId;
                            break;
                        }
                    }
                }

                // 3. Check CModelInfo names
                if (foundModelId == -1) {
                    for (int mId = 0; mId < CModelInfo::NUM_MODEL_INFOS && mId < TOTAL_DFF_MODEL_IDS; ++mId) {
                        CBaseModelInfo* mi = CModelInfo::GetModelInfo(mId);
                        if (mi && mi->m_modelName[0] != '\0') {
                            std::string mName = mi->m_modelName;
                            std::transform(mName.begin(), mName.end(), mName.begin(), ::tolower);
                            if (mName == baseName) {
                                foundModelId = mId;
                                break;
                            }
                        }
                    }
                }

                if (foundModelId != -1 && foundModelId < TOTAL_DFF_MODEL_IDS) {
                    if (CStreaming::GetInfo(foundModelId).m_nCdSize < neededSectors) {
                        CStreaming::GetInfo(foundModelId).m_nCdSize = neededSectors;
                        FLog("VFS: Pre-set DFF CdSize for modelId %d (%s) = %u sectors (%zu bytes)", foundModelId, baseName.c_str(), neededSectors, fileSize);
                    }
                }
            }
            // If .txd
            else if (lowerName.size() > 4 && lowerName.substr(lowerName.size() - 4) == ".txd") {
                std::string baseName = lowerName.substr(0, lowerName.size() - 4);
                int foundTxdSlot = -1;

                // Check TXD pool
                if (CTxdStore::ms_pTxdPool) {
                    for (int tSlot = 0; tSlot < CTxdStore::ms_pTxdPool->GetSize(); ++tSlot) {
                        TxdDef* txd = CTxdStore::ms_pTxdPool->GetAt(tSlot);
                        if (txd && txd->name[0] != '\0') {
                            std::string txdName = txd->name;
                            std::transform(txdName.begin(), txdName.end(), txdName.begin(), ::tolower);
                            if (txdName == baseName) {
                                foundTxdSlot = tSlot;
                                break;
                            }
                        }
                    }
                }

                // Check vehicles by name if TXD pool not yet indexed
                if (foundTxdSlot == -1) {
                    for (int vId = 400; vId <= 611; ++vId) {
                        const char* vName = GetVehicleModelName(vId);
                        if (vName && baseName == vName) {
                            CBaseModelInfo* mi = CModelInfo::GetModelInfo(vId);
                            if (mi) {
                                foundTxdSlot = mi->m_nTxdIndex;
                                break;
                            }
                        }
                    }
                }

                if (foundTxdSlot != -1) {
                    int txdModelId = RESOURCE_ID_TXD + foundTxdSlot;
                    if (txdModelId < RESOURCE_ID_COL) {
                        if (CStreaming::GetInfo(txdModelId).m_nCdSize < neededSectors) {
                            CStreaming::GetInfo(txdModelId).m_nCdSize = neededSectors;
                            FLog("VFS: Pre-set TXD CdSize for txdModelId %d (%s) = %u sectors (%zu bytes)", txdModelId, baseName.c_str(), neededSectors, fileSize);
                        }
                    }
                }
            }
        }
        closedir(dir);
    }
}

bool (*ConvertBufferToObject_orig)(uint8* fileBuffer, int32 modelId) = nullptr;

bool ConvertBufferToObject_hook(uint8* fileBuffer, int32 modelId) {
    if (!ConvertBufferToObject_orig) return false;

    try {
        std::string customFileName = "";

        if (IsModelDFF(modelId)) {
            const char* vehName = GetVehicleModelName(modelId);
            if (vehName) {
                customFileName = std::string(vehName) + ".dff";
            } else {
                CBaseModelInfo* mi = CModelInfo::GetModelInfo(modelId);
                if (mi && mi->m_modelName[0] != '\0') {
                    customFileName = std::string(mi->m_modelName) + ".dff";
                } else {
                    customFileName = std::to_string(modelId) + ".dff";
                }
            }
        } else if (IsModelTXD(modelId)) {
            int32 txdSlot = ModelIdToTXD(modelId);
            if (CTxdStore::ms_pTxdPool && txdSlot >= 0 && txdSlot < CTxdStore::ms_pTxdPool->GetSize()) {
                TxdDef* txd = CTxdStore::ms_pTxdPool->GetAt(txdSlot);
                if (txd && txd->name[0] != '\0') {
                    customFileName = std::string(txd->name) + ".txd";
                }
            }
            if (customFileName.empty()) {
                for (int vId = 400; vId <= 611; ++vId) {
                    CBaseModelInfo* mi = CModelInfo::GetModelInfo(vId);
                    if (mi && mi->m_nTxdIndex == txdSlot) {
                        const char* vehName = GetVehicleModelName(vId);
                        if (vehName) {
                            customFileName = std::string(vehName) + ".txd";
                            break;
                        }
                    }
                }
            }
        }

        if (!customFileName.empty()) {
            std::string resolvedPath;
            FILE* f = OpenCustomModFile(customFileName, resolvedPath);
            if (!f && IsModelDFF(modelId)) {
                std::string altName = std::to_string(modelId) + ".dff";
                if (altName != customFileName) {
                    f = OpenCustomModFile(altName, resolvedPath);
                    if (f) customFileName = altName;
                }
            }

            if (f) {
                fseek(f, 0, SEEK_END);
                size_t fileSize = ftell(f);
                fseek(f, 0, SEEK_SET);

                if (fileSize > 0 && fileSize < 256 * 1024 * 1024) {
                    uint32_t neededSectors = static_cast<uint32_t>((fileSize + 2047) / 2048);
                    size_t paddedSize = static_cast<size_t>(neededSectors) * 2048;

                    uint8_t* plainBuf = static_cast<uint8_t*>(malloc(paddedSize));
                    uint8_t* decBuf = static_cast<uint8_t*>(malloc(paddedSize));

                    if (plainBuf && decBuf) {
                        memset(plainBuf, 0, paddedSize);
                        memset(decBuf, 0, paddedSize);

                        size_t bytesRead = fread(plainBuf, 1, fileSize, f);
                        fclose(f);

                        if (bytesRead == fileSize) {
                            memcpy(decBuf, plainBuf, fileSize);
                            DecryptVFSBuffer(decBuf, fileSize);

                            uint32_t oldCdSize = CStreaming::GetInfo(modelId).m_nCdSize;
                            if (CStreaming::GetInfo(modelId).m_nCdSize < neededSectors) {
                                CStreaming::GetInfo(modelId).m_nCdSize = neededSectors;
                            }

                            // Select the valid RenderWare buffer (plain or decrypted)
                            uint8_t* targetBuf = nullptr;
                            uint8_t* unusedBuf = nullptr;
                            if (IsValidRenderWareBuffer(plainBuf, fileSize)) {
                                targetBuf = plainBuf;
                                unusedBuf = decBuf;
                            } else if (IsValidRenderWareBuffer(decBuf, fileSize)) {
                                targetBuf = decBuf;
                                unusedBuf = plainBuf;
                            } else {
                                targetBuf = plainBuf;
                                unusedBuf = decBuf;
                            }

                            if (unusedBuf) free(unusedBuf);

                            FLog("VFS: Converting %s for modelId %d (%zu bytes, %u sectors)...", customFileName.c_str(), modelId, fileSize, neededSectors);
                            bool res = ConvertBufferToObject_orig(targetBuf, modelId);

                            if (res) {
                                CStreaming::GetInfo(modelId).m_nLoadState = LOADSTATE_LOADED;
                                {
                                    std::lock_guard<std::recursive_mutex> lock(g_vfsMutex);
                                    auto it = g_vfsCustomModelBuffers.find(modelId);
                                    if (it != g_vfsCustomModelBuffers.end()) {
                                        free(it->second);
                                    }
                                    g_vfsCustomModelBuffers[modelId] = targetBuf;
                                }
                                FLog("VFS: ConvertBufferToObject SUCCESS for modelId %d (%s)", modelId, customFileName.c_str());
                                return true;
                            } else {
                                free(targetBuf);
                                CStreaming::GetInfo(modelId).m_nCdSize = oldCdSize;
                                FLog("VFS: Warning: Failed to convert custom asset %s for model %d. Falling back to stock asset.", resolvedPath.c_str(), modelId);
                            }
                        } else {
                            free(plainBuf);
                            free(decBuf);
                        }
                    } else {
                        if (plainBuf) free(plainBuf);
                        if (decBuf) free(decBuf);
                        fclose(f);
                    }
                } else {
                    fclose(f);
                }
            }
        }
    } catch (...) {
        FLog("VFS: Exception caught in ConvertBufferToObject_hook");
    }

    return ConvertBufferToObject_orig(fileBuffer, modelId);
}

std::vector<uintptr_t> g_TexturesToDestroy;

static uintptr_t CollectTexturesCB(uintptr_t texture, void* data) {
    if (texture) {
        g_TexturesToDestroy.push_back(texture);
    }
    return 1;
}

void (*RemoveTxd_orig)(int32 index) = nullptr;
void RemoveTxd_hook(int32 index) {
    int32 refCount = CTxdStore::GetNumRefs(index);

    if (refCount <= 1) {
        uintptr_t pTxdDict = CTxdStore::GetTxd(index);

        if (pTxdDict) {
            g_TexturesToDestroy.clear();

            // RwTexDictionaryForAllTextures
            CHook::CallFunction<uintptr_t>(g_libGTASA + (VER_x32 ? 0x1E9C3C + 1 : 0x287AA8),
                                           pTxdDict,
                                           (uintptr_t)CollectTexturesCB,
                                           0);

            for (uintptr_t tex : g_TexturesToDestroy) {
                // Force refCount to 1 so RenderWare destroys raster (VRAM)
                *(int32_t*)(tex + (VER_x32 ? 0x54 : 0x54*2)) = 1;

                // RwTextureDestroy
                CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x1DB764 + 1 : 0x277C60), tex);
            }
            g_TexturesToDestroy.clear();
        }
    }

    if (RemoveTxd_orig) {
        RemoveTxd_orig(index);
    }
}

static void (*CBaseModelInfo_AddRef_orig)(uintptr_t thiz) = nullptr;
static void CBaseModelInfo_AddRef_hook(uintptr_t thiz) {
    if (!thiz || thiz < 0x10000 || (thiz & 0xFFFFFFFF00000000ULL) == 0x46f500000000ULL) return;
    if (CBaseModelInfo_AddRef_orig) CBaseModelInfo_AddRef_orig(thiz);
}

static void (*CEntity_AttachToRwObject_orig)(CEntityGTA* thiz, RwObject* obj, bool updateMatrix) = nullptr;
static void CEntity_AttachToRwObject_hook(CEntityGTA* thiz, RwObject* obj, bool updateMatrix) {
    if (!thiz || !obj || reinterpret_cast<uintptr_t>(thiz) < 0x10000) return;
    if (thiz->m_nModelIndex >= CModelInfo::NUM_MODEL_INFOS || !CModelInfo::GetModelInfo(thiz->m_nModelIndex)) return;
    if (CEntity_AttachToRwObject_orig) CEntity_AttachToRwObject_orig(thiz, obj, updateMatrix);
}

void InstallSpecialHooks()
{
    InjectHooks();

    InstallUrezHooks();

    CHook::InlineHook("_ZN14CBaseModelInfo6AddRefEv", &CBaseModelInfo_AddRef_hook, &CBaseModelInfo_AddRef_orig);
    CHook::InlineHook("_ZN7CEntity16AttachToRwObjectEP8RwObjectb", &CEntity_AttachToRwObject_hook, &CEntity_AttachToRwObject_orig);

    CHook::Redirect("_ZN5CGame20InitialiseRenderWareEv", &CGame::InitialiseRenderWare);
    CHook::InstallPLT(g_libGTASA + (VER_x32 ? 0x6785FC : 0x84EC20), &StartGameScreen__OnNewGameCheck_hook, &StartGameScreen__OnNewGameCheck);

    CHook::InlineHook("_Z10NvUtilInitv", &NvUtilInit_hook, &NvUtilInit);

    CHook::RET("_ZN12CCutsceneMgr16LoadCutsceneDataEPKc"); // LoadCutsceneData
    CHook::RET("_ZN12CCutsceneMgr10InitialiseEv");			// CCutsceneMgr::Initialise

    CHook::Redirect("_Z7NvFOpenPKcS0_bb", &NvFOpen);

    CHook::InlineHook("_ZN14MainMenuScreen6UpdateEf", &MainMenuScreen__Update_hook, &MainMenuScreen__Update);

    CHook::RET("_ZN4CPed31RemoveWeaponWhenEnteringVehicleEi"); // CPed::RemoveWeaponWhenEnteringVehicle

    CHook::InstallPLT(g_libGTASA + (VER_x32 ? 0x6701D4 : 0x840708), &RLEDecompress_hook, &RLEDecompress);

    CHook::InlineHook("_Z11OS_FileReadPvS_i", &OS_FileRead_hook, &OS_FileRead);

    CHook::InlineHook(g_libGTASA + (VER_x32 ? 0x001E59F0 : 0x280E44), &RwStreamOpen_hook, &RwStreamOpen_orig);
    CHook::InlineHook(g_libGTASA + (VER_x32 ? 0x001E5958 : 0x280D24), &RwStreamClose_hook, &RwStreamClose_orig);
    CHook::InlineHook(g_libGTASA + (VER_x32 ? 0x2D2FD0 : 0x395114), &ConvertBufferToObject_hook, &ConvertBufferToObject_orig);
    // CHook::InlineHook(g_libGTASA + (VER_x32 ? 0x5D40B8 : 0x6F9130), &RemoveTxd_hook, &RemoveTxd_orig);
}

#include <EGL/egl.h>
#include <GLES2/gl2.h>   // If using OpenGL ES 2.0 or 3.0

static bool IsSafePhysical(CPhysical* thiz) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return false;
    if (!thiz->m_matrix || !thiz->m_pRwObject) return false;
    RwMatrix mat = thiz->m_matrix->ToRwMatrix();
    if (!std::isfinite(mat.pos.x) || !std::isfinite(mat.pos.y) || !std::isfinite(mat.pos.z)) return false;
    if (std::abs(mat.pos.x) >= 2990.0f || std::abs(mat.pos.y) >= 2990.0f || std::abs(mat.pos.z) >= 2990.0f) return false;
    if (GetPtrNodeDoubleLinkPool() && GetPtrNodeDoubleLinkPool()->GetNoOfUsedSpaces() >= 99900) return false;
    if (GetEntryInfoNodePool() && GetEntryInfoNodePool()->GetNoOfUsedSpaces() >= 99900) return false;
    return true;
}

static bool IsValidColModel(CColModel* colModel) {
    if (!colModel) return false;
    if (reinterpret_cast<uintptr_t>(colModel) < 0x10000 || !IsValidReadPtr(colModel, sizeof(void*))) return false;
    CCollisionData* cd = colModel->m_pColData;
    if (!cd) return true;
    if (reinterpret_cast<uintptr_t>(cd) < 0x10000 || !IsValidReadPtr(cd, sizeof(void*))) return false;
    if (cd->m_nNumTriangles > 0 && (!cd->m_pTriangles || !cd->m_pTrianglePlanes)) return false;
    if (cd->m_nNumSpheres > 0 && !cd->m_pSpheres) return false;
    if (cd->m_nNumBoxes > 0 && !cd->m_pBoxes) return false;
    return true;
}

static int32_t (*CCollision_ProcessColModels_orig)(const CMatrix& mat1, CColModel& colModel1, const CMatrix& mat2, CColModel& colModel2, void* pPoints1, void* pPoints2, float* fDepth, bool bUnk) = nullptr;
static int32_t CCollision_ProcessColModels_hook(const CMatrix& mat1, CColModel& colModel1, const CMatrix& mat2, CColModel& colModel2, void* pPoints1, void* pPoints2, float* fDepth, bool bUnk) {
    if (!IsValidColModel(&colModel1) || !IsValidColModel(&colModel2)) {
        return 0;
    }
    if (CCollision_ProcessColModels_orig && IsValidReadPtr((void*)CCollision_ProcessColModels_orig, 4)) {
        return CCollision_ProcessColModels_orig(mat1, colModel1, mat2, colModel2, pPoints1, pPoints2, fDepth, bUnk);
    }
    return 0;
}

static void (*CPhysical_Add_orig)(CPhysical* thiz) = nullptr;
static void CPhysical_Add_hook(CPhysical* thiz) {
    if (!IsSafePhysical(thiz)) return;

    if (CPhysical_Add_orig && IsValidReadPtr((void*)CPhysical_Add_orig, 4)) {
        SAFE_NATIVE_CALL(CPhysical_Add_orig(thiz));
    }
}

static void (*CPhysical_RemoveAndAdd_orig)(CPhysical* thiz) = nullptr;
static void CPhysical_RemoveAndAdd_hook(CPhysical* thiz) {
    if (!IsSafePhysical(thiz)) return;

    if (CPhysical_RemoveAndAdd_orig && IsValidReadPtr((void*)CPhysical_RemoveAndAdd_orig, 4)) {
        SAFE_NATIVE_CALL(CPhysical_RemoveAndAdd_orig(thiz));
    }
}

static RwMatrix* (*RpHAnimHierarchyGetMatrixArray_orig)(void* hierarchy) = nullptr;
static RwMatrix* RpHAnimHierarchyGetMatrixArray_hook(void* hierarchy) {
    if (!hierarchy || reinterpret_cast<uintptr_t>(hierarchy) < 0x10000 || !IsValidReadPtr(hierarchy, sizeof(void*))) {
        return nullptr;
    }
    if (RpHAnimHierarchyGetMatrixArray_orig && IsValidReadPtr((void*)RpHAnimHierarchyGetMatrixArray_orig, 4)) {
        return RpHAnimHierarchyGetMatrixArray_orig(hierarchy);
    }
    return nullptr;
}

static void (*CPedModelInfo_CreateHitColModelSkinned_orig)(void* thiz, void* pClump) = nullptr;
static void CPedModelInfo_CreateHitColModelSkinned_hook(void* thiz, void* pClump) {
    if (!thiz || !pClump || reinterpret_cast<uintptr_t>(pClump) < 0x10000 || !IsValidReadPtr(pClump, sizeof(void*))) return;

    if (CPedModelInfo_CreateHitColModelSkinned_orig && IsValidReadPtr((void*)CPedModelInfo_CreateHitColModelSkinned_orig, 4)) {
        SAFE_NATIVE_CALL(CPedModelInfo_CreateHitColModelSkinned_orig(thiz, pClump));
    }
}

static RwBool (*RwTextureDestroy_orig)(RwTexture* texture) = nullptr;
static RwBool RwTextureDestroy_hook(RwTexture* texture) {
    uintptr_t addr = reinterpret_cast<uintptr_t>(texture);
    if (addr < 0x10000 || (addr & 3) != 0 || !IsValidReadPtr(texture, 16)) {
        return 0;
    }
    return RwTextureDestroy_orig ? RwTextureDestroy_orig(texture) : 0;
}

static void (*CPedIntelligence_FlushImmediately_orig)(void* thiz, bool bSetPrimaryDefaultTask) = nullptr;
static void CPedIntelligence_FlushImmediately_hook(void* thiz, bool bSetPrimaryDefaultTask) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return;

    if (CPedIntelligence_FlushImmediately_orig && IsValidReadPtr((void*)CPedIntelligence_FlushImmediately_orig, 4)) {
        SAFE_NATIVE_CALL(CPedIntelligence_FlushImmediately_orig(thiz, bSetPrimaryDefaultTask));
    }
}

static void (*CTaskManager_SetTaskSecondary_orig)(CTaskManager* thiz, void* pTask, int taskSlot) = nullptr;
static void CTaskManager_SetTaskSecondary_hook(CTaskManager* thiz, void* pTask, int taskSlot) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return;

    if (pTask != nullptr && !IsValidReadPtr(pTask, sizeof(void*))) {
        return;
    }

    if (CTaskManager_SetTaskSecondary_orig && IsValidReadPtr((void*)CTaskManager_SetTaskSecondary_orig, 4)) {
        SAFE_NATIVE_CALL(CTaskManager_SetTaskSecondary_orig(thiz, pTask, taskSlot));
    }
}

static void (*CTaskManager_SetTaskPrimary_orig)(CTaskManager* thiz, void* pTask, int taskSlot, bool bIsGroupTask) = nullptr;
static void CTaskManager_SetTaskPrimary_hook(CTaskManager* thiz, void* pTask, int taskSlot, bool bIsGroupTask) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return;

    if (pTask != nullptr && !IsValidReadPtr(pTask, sizeof(void*))) {
        return;
    }

    if (CTaskManager_SetTaskPrimary_orig && IsValidReadPtr((void*)CTaskManager_SetTaskPrimary_orig, 4)) {
        SAFE_NATIVE_CALL(CTaskManager_SetTaskPrimary_orig(thiz, pTask, taskSlot, bIsGroupTask));
    }
}

static void (*CTaskManager_FlushImmediately_orig)(CTaskManager* thiz) = nullptr;
static void CTaskManager_FlushImmediately_hook(CTaskManager* thiz) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return;

    if (CTaskManager_FlushImmediately_orig && IsValidReadPtr((void*)CTaskManager_FlushImmediately_orig, 4)) {
        SAFE_NATIVE_CALL(CTaskManager_FlushImmediately_orig(thiz));
    }

    for (int i = 0; i < 5; i++) {
        thiz->m_aPrimaryTasks[i] = nullptr;
    }
    for (int i = 0; i < 6; i++) {
        thiz->m_aSecondaryTasks[i] = nullptr;
    }
}

static void (*CPedIntelligence_Process_orig)(void* thiz) = nullptr;
static void CPedIntelligence_Process_hook(void* thiz) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return;

    if (CPedIntelligence_Process_orig && IsValidReadPtr((void*)CPedIntelligence_Process_orig, 4)) {
        SAFE_NATIVE_CALL(CPedIntelligence_Process_orig(thiz));
    }
}

static void (*CEventHandler_HandleEvents_orig)(void* thiz) = nullptr;
static void CEventHandler_HandleEvents_hook(void* thiz) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !IsValidReadPtr(thiz, sizeof(void*))) return;

    if (CEventHandler_HandleEvents_orig && IsValidReadPtr((void*)CEventHandler_HandleEvents_orig, 4)) {
        SAFE_NATIVE_CALL(CEventHandler_HandleEvents_orig(thiz));
    }
}

static void (*IKChainManager_LookAt_orig)(void* thiz, char* a2, void* pPed, void* pEntity, int a5, int a6, void* pVec, float a8, int a9, int a10, uint8_t a11) = nullptr;
static void IKChainManager_LookAt_hook(void* thiz, char* a2, void* pPed, void* pEntity, int a5, int a6, void* pVec, float a8, int a9, int a10, uint8_t a11) {
    if (!thiz || reinterpret_cast<uintptr_t>(thiz) < 0x10000 || !pPed || reinterpret_cast<uintptr_t>(pPed) < 0x10000) return;
    if (!IsValidReadPtr(thiz, sizeof(void*)) || !IsValidReadPtr(pPed, sizeof(void*))) return;

    if (pEntity != nullptr && !IsValidReadPtr(pEntity, sizeof(void*))) return;

    if (IKChainManager_LookAt_orig && IsValidReadPtr((void*)IKChainManager_LookAt_orig, 4)) {
        SAFE_NATIVE_CALL(IKChainManager_LookAt_orig(thiz, a2, pPed, pEntity, a5, a6, pVec, a8, a9, a10, a11));
    }
}

void InstallHooks()
{
    CHook::InlineHook("_ZN16CPedIntelligence7ProcessEv", (void*)&CPedIntelligence_Process_hook, (void**)&CPedIntelligence_Process_orig);
    CHook::InlineHook("_ZN13CEventHandler12HandleEventsEv", (void*)&CEventHandler_HandleEvents_hook, (void**)&CEventHandler_HandleEvents_orig);
    CHook::InlineHook("_ZN16IKChainManager_c6LookAtEPcP4CPedP7CEntityiiP5RwV3dhfiih", (void*)&IKChainManager_LookAt_hook, (void**)&IKChainManager_LookAt_orig);
    CHook::InlineHook("_ZN16CPedIntelligence16FlushImmediatelyEb", (void*)&CPedIntelligence_FlushImmediately_hook, (void**)&CPedIntelligence_FlushImmediately_orig);
    CHook::InlineHook("_ZN12CTaskManager16SetTaskSecondaryEP5CTaski", (void*)&CTaskManager_SetTaskSecondary_hook, (void**)&CTaskManager_SetTaskSecondary_orig);
    CHook::InlineHook("_ZN12CTaskManager7SetTaskEP5CTaskib", (void*)&CTaskManager_SetTaskPrimary_hook, (void**)&CTaskManager_SetTaskPrimary_orig);
    CHook::InlineHook("_ZN12CTaskManager16FlushImmediatelyEv", &CTaskManager_FlushImmediately_hook, &CTaskManager_FlushImmediately_orig);
    CHook::InlineHook("_ZN9CPhysical3AddEv", &CPhysical_Add_hook, &CPhysical_Add_orig);
    CHook::InlineHook("_ZN9CPhysical12RemoveAndAddEv", &CPhysical_RemoveAndAdd_hook, &CPhysical_RemoveAndAdd_orig);
    CHook::InlineHook("_ZN10CCollision16ProcessColModelsERK7CMatrixR9CColModelS2_S4_P9CColPointS6_Pfb", &CCollision_ProcessColModels_hook, &CCollision_ProcessColModels_orig);
    CHook::InlineHook("_Z29RpHAnimHierarchyGetMatrixArrayP18RpHAnimHierarchy", &RpHAnimHierarchyGetMatrixArray_hook, &RpHAnimHierarchyGetMatrixArray_orig);
    CHook::InlineHook("_ZN14CPedModelInfo27CreateHitColModelSkinnedEP7RpClump", &CPedModelInfo_CreateHitColModelSkinned_hook, &CPedModelInfo_CreateHitColModelSkinned_orig);
    CHook::InlineHook("_Z16RwTextureDestroyP9RwTexture", &RwTextureDestroy_hook, &RwTextureDestroy_orig);

    CHook::Redirect("_Z13Render2dStuffv", &Render2dStuff);
    CHook::Redirect("_Z13RenderEffectsv", &RenderEffects);
    CHook::InlineHook("_Z14AND_TouchEventiiii", &AND_TouchEvent_hook, &AND_TouchEvent);

    CHook::Redirect("_ZN11CHudColours12GetIntColourEh", &CHudColours__GetIntColour); // dangerous
    CHook::Redirect("_ZN6CRadar19GetRadarTraceColourEjhh", &CRadar__GetRadarTraceColor); // dangerous
    CHook::InlineHook("_ZN6CRadar12SetCoordBlipE9eBlipType7CVectorj12eBlipDisplayPc", &CRadar__SetCoordBlip_hook, &CRadar__SetCoordBlip);
    CHook::InlineHook("_ZN6CRadar20DrawRadarGangOverlayEb", &CRadar_DrawRadarGangOverlay_hook, &CRadar_DrawRadarGangOverlay);

    CHook::Redirect("_Z10GetTexturePKc", &CUtil::GetTexture);

    CHook::InlineHook("_ZN14MainMenuScreen6OnExitEv", &MainMenuScreen__OnExit_hook, &MainMenuScreen__OnExit);

    CHook::InlineHook("_ZN17CTaskSimpleUseGun17RemoveStanceAnimsEP4CPedf", &CTaskSimpleUseGun__RemoveStanceAnims_hook, &CTaskSimpleUseGun__RemoveStanceAnims);

    // Bullet sync
    CHook::InlineHook("_ZN7CWeapon14FireInstantHitEP7CEntityP7CVectorS3_S1_S3_S3_bb", &CWeapon__FireInstantHit_hook, &CWeapon__FireInstantHit);
    CHook::InlineHook("_ZN7CWeapon10FireSniperEP4CPedP7CEntityP7CVector", &CWeapon__FireSniper_hook, &CWeapon__FireSniper);
    CHook::InlineHook("_ZN10CCollision15TestLineOfSightERK8CColLineRK7CMatrixR9CColModelbb", &CCollision__TestLineOfSight_hook, (void**)&CCollision__TestLineOfSight_orig);
    CHook::InlineHook("_ZN6CWorld18ProcessLineOfSightERK7CVectorS2_R9CColPointRP7CEntitybbbbbbbb", &CWorld__ProcessLineOfSight_hook, &CWorld__ProcessLineOfSight);
    CHook::InlineHook("_ZN28CPedDamageResponseCalculator21ComputeDamageResponseEP4CPedR18CPedDamageResponseb", &CPedDamageResponseCalculator__ComputeDamageResponse_hook, &CPedDamageResponseCalculator__ComputeDamageResponse);
    CHook::InlineHook("_ZN7CWeapon18ProcessLineOfSightERK7CVectorS2_R9CColPointRP7CEntity11eWeaponTypeS6_bbbbbbb", &CWeapon__ProcessLineOfSight_hook, &CWeapon__ProcessLineOfSight);
    CHook::InlineHook("_ZN11CBulletInfo9AddBulletEP7CEntity11eWeaponType7CVectorS3_", &CBulletInfo_AddBullet_hook, &CBulletInfo_AddBullet);

    //CHook::InlineHook("_ZN11CFileLoader18LoadObjectInstanceEPKc", &CFileLoader__LoadObjectInstance_hook, &CFileLoader__LoadObjectInstance);

    CHook::InlineHook("_ZN6CRadar9ClearBlipEi", &CRadar_ClearBlip_hook, &CRadar_ClearBlip);

    CHook::InlineHook("_ZN10CCollision19ProcessVerticalLineERK8CColLineRK7CMatrixR9CColModelR9CColPointRfbbP15CStoredCollPoly", &CCollision__ProcessVerticalLine_hook, &CCollision__ProcessVerticalLine);

    CHook::InlineHook("_ZN19CUpsideDownCarCheck15IsCarUpsideDownEPK8CVehicle", &CUpsideDownCarCheck__IsCarUpsideDown_hook, &CUpsideDownCarCheck__IsCarUpsideDown);

    CHook::InlineHook("_ZN16CTaskSimpleGetUp10ProcessPedEP4CPed", &CTaskSimpleGetUp__ProcessPed_hook, &CTaskSimpleGetUp__ProcessPed); // CTaskSimpleGetUp::ProcessPed
    CHook::InlineHook("_ZN7CObject6RenderEv", &CObject_Render_hook, & CObject_Render);

    CHook::Redirect("_Z19PlayerIsEnteringCarv", &PlayerIsEnteringCar);
    if(*(uint8_t *)(g_libGTASA + (VER_x32 ? 0x6B8B9C:0x896135)))
    {
        CHook::Redirect("_ZNK14TextureListing11GetMipCountEv", &getmip);
    }

    if (!eglGetProcAddress("glAlphaFuncQCOM")) {
        // If "glAlphaFuncQCOM" is not available, try "glAlphaFunc"

        if (eglGetProcAddress("glAlphaFunc")) {
            // If "glAlphaFunc" is found, store the address in the global library
            *((void**)(g_libGTASA + (VER_x32 ? 0x6BCBF8:0x89A1B0))) = (void*)eglGetProcAddress("glAlphaFunc");
        } else {
            // If neither function is available, hook the fallback symbol
            CHook::Redirect("_Z25RQ_Command_rqSetAlphaTestRPc", &RQCommand_rqSetAlphaTest);
        }
    }

    CHook::Redirect("_ZN4CHID12GetInputTypeEv", &GetInputType);

#if VER_x32
    CHook::InlineHook("_ZN14CAnimBlendNode12FindKeyFrameEf", &CAnimBlendNode__FindKeyFrame_hook, &CAnimBlendNode__FindKeyFrame);
    CHook::InlineHook("_ZN15CClumpModelInfo14GetFrameFromIdEP7RpClumpi", &CClumpModelInfo_GetFrameFromId_hook, &CClumpModelInfo_GetFrameFromId);
#endif

    CHook::InlineHook("_ZN13FxEmitterBP_c6RenderEP8RwCamerajfh", &FxEmitterBP_c__Render_hook, &FxEmitterBP_c__Render);
    CHook::InlineHook("_Z23RwResourcesFreeResEntryP10RwResEntry", &RwResourcesFreeResEntry_hook, &RwResourcesFreeResEntry);

    //CHook::InlineHook("_ZN9CRenderer24RenderEverythingBarRoadsEv", &CRenderer_RenderEverythingBarRoads_hook, &CRenderer_RenderEverythingBarRoads);

    ms_fAspectRatio = (float*)(g_libGTASA+(VER_x32 ? 0xA26A90:0xCC7F00));
    CHook::InlineHook("_ZN4CHud14DrawCrossHairsEv", &DrawCrosshair_hook, &DrawCrosshair);

    // retexture
    CHook::InlineHook("_ZN7CEntity6RenderEv", &CEntity_Render_hook, &CEntity_Render);

    // Safe entity model & flying component hooks (prevents SIGSEGV at 0x2c on vehicle explosion/damage)
    CHook::InlineHook("_ZN7CEntity19HasPreRenderEffectsEv", (void*)&CEntity_HasPreRenderEffects_hook, (void**)&CEntity_HasPreRenderEffects_orig);
    CHook::InlineHook("_ZN7CEntity21SetModelIndexNoCreateEj", (void*)&CEntity_SetModelIndexNoCreate_hook, (void**)&CEntity_SetModelIndexNoCreate_orig);
    CHook::InlineHook("_ZN11CAutomobile20SpawnFlyingComponentEij", (void*)&CAutomobile_SpawnFlyingComponent_hook, (void**)&CAutomobile_SpawnFlyingComponent_orig);
    CHook::InlineHook("_ZN7CEntity40GetDistanceFromCentreOfMassToBaseOfModelEv", (void*)&CEntity_GetDistanceFromCentreOfMassToBaseOfModel_hook, (void**)&CEntity_GetDistanceFromCentreOfMassToBaseOfModel_orig);
    CHook::InlineHook("_ZN11CTheScripts26ClearSpaceForMissionEntityERK7CVectorP7CEntity", (void*)&CTheScripts_ClearSpaceForMissionEntity_hook, (void**)&CTheScripts_ClearSpaceForMissionEntity_orig);
    CHook::InlineHook("_ZN7CEntity14CreateRwObjectEv", (void*)&CEntity_CreateRwObject_hook, (void**)&CEntity_CreateRwObject_orig);

    //CHook::InlineHook("_ZN26CAEGlobalWeaponAudioEntity21ServiceAmbientGunFireEv", &TaskEnterVehicleHook, &TaskEnterVehicle);
#if !VER_x32
    CHook::Write(g_libGTASA + 0x5DF790, 0x90000AA9);
    CHook::Write(g_libGTASA + 0x5DF794, 0xBD48D521);
#endif

    CHook::InlineHook("_ZN5CDraw6SetFOVEfb", &CDraw__SetFOV_hook, &CDraw__SetFOV);

    CHook::InlineHook("_ZN10CStreaming5Init2Ev", &CStreaming__Init2_hook, &CStreaming__Init2);

/*#if VER_x32
    CHook::InstallPLT( g_libGTASA + 0x66F3D4, &mpg123_param_hook, &mpg123_param);
#else
    CHook::Write(g_libGTASA + 0x339134, 0x52846C02);
    CHook::Write(g_libGTASA + 0x339404, 0x52846C02);
#endif*/

    HookCPad();
}
