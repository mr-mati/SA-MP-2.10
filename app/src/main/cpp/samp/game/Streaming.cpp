//
// Created by x1y2z on 11.01.2023.
//

#include "Streaming.h"
#include "../vendor/armhook/patch.h"
#include "StreamingInfo.h"
#include "game/Models/ModelInfo.h"
#include "game/Animation/AnimManager.h"
#include "TxdStore.h"
#include "game.h"
#include "net/netgame.h"
#include "game/Collision/ColStore.h"
#include "IplStore.h"
#include "Camera.h"
#include "Renderer.h"
#include <algorithm>
#include <functional>
#include <vector>
#include <iostream>

extern UI *pUI;

bool CStreaming::TryLoadModel(int modelId) {
    if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL) {
        return false;
    }

    CBaseModelInfo* mi = CModelInfo::GetModelInfo(modelId);
    if (!mi) {
        if (modelId >= 0 && modelId < TOTAL_DFF_MODEL_IDS) {
            mi = CModelInfo::AddAtomicModel(modelId);
        }
    }

    CStreamingInfo& info = CStreaming::GetInfo(modelId);
    if (info.IsLoaded()) {
        return true;
    }

    if (IsModelDFF(modelId) && mi && mi->m_nTxdIndex != -1) {
        int txdModelId = TXDToModelId(mi->m_nTxdIndex);
        if (txdModelId >= 0 && txdModelId < RESOURCE_ID_TOTAL) {
            CStreamingInfo& txdInfo = CStreaming::GetInfo(txdModelId);
            if (!txdInfo.IsLoaded()) {
                CStreaming::RequestModel(txdModelId, STREAMING_GAME_REQUIRED | STREAMING_PRIORITY_REQUEST);
            }
        }
    }

    CStreaming::RequestModel(modelId, STREAMING_GAME_REQUIRED | STREAMING_PRIORITY_REQUEST);
    CStreaming::LoadAllRequestedModels(true);

    if (!info.IsLoaded()) {
        CStreaming::FlushChannels();
        CStreaming::LoadAllRequestedModels(false);
    }

    return info.IsLoaded();
}

// Finishes loading all channels. (So both channels will be `IDLE` after it returns)
// Blocking. (Calls `CdStreamSync`)
void CStreaming::FlushChannels()
{
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x2D4878 + 1 : 0x396D1C));
}

void CStreaming::ClearFlagForAll(uint32 streamingFlag) {
    for (auto i = 0; i < RESOURCE_ID_TOTAL; i++) {
        GetInfo(i).ClearFlags(streamingFlag);
    }
}

bool CStreaming::AreAnimsUsedByRequestedModels(int32 animModelId) {
    if (!ms_pStartRequestedList || !ms_pEndRequestedList) return false;

    for (auto info = ms_pStartRequestedList->GetNext(); info && info != ms_pEndRequestedList; info = info->GetNext()) {
        const auto modelId = GetModelFromInfo(info);
        if (modelId >= 0 && modelId < RESOURCE_ID_TOTAL && IsModelDFF(modelId)) {
            auto mi = CModelInfo::GetModelInfo(modelId);
            if (mi && mi->GetAnimFileIndex() == animModelId)
                return true;
        }
    }

    for (auto & channel : ms_channel) {
        for (const auto& modelId : channel.modelIds) {
            if (modelId != MODEL_INVALID && modelId >= 0 && modelId < RESOURCE_ID_TOTAL && IsModelDFF(modelId)) {
                auto mi = CModelInfo::GetModelInfo(modelId);
                if (mi && mi->GetAnimFileIndex() == animModelId)
                    return true;
            }
        }
    }

    return false;
}

void CStreaming::RemoveTxdModel(int32 modelId) {
    if (modelId < 0) return;
    int32 absTxdId = TXDToModelId(modelId);
    if (absTxdId >= 0 && absTxdId < RESOURCE_ID_TOTAL) {
        RemoveModel(absTxdId);
    }
}

void CStreaming::RemoveModelIfNoRefs(int32 modelId) {
    if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL) return;
    CStreamingInfo& streamingInfo = GetInfo(modelId);
    if (streamingInfo.IsLoaded()) {
        auto mi = CModelInfo::GetModelInfo(modelId);
        if (!mi || !mi->m_nRefCount) {
            RemoveModel(modelId);
            streamingInfo.ClearAllFlags();
        }
    }
}

void CStreaming::SetModelIsDeletable(int32 modelId) {
    if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL) return;
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x2D6788 + 1 : 0x399090), modelId);
}

void CStreaming::RemoveModel(int32 modelId) {
    if (modelId == MODEL_MALE01)
        return;
    if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL) return;

    CStreamingInfo& streamingInfo = GetInfo(modelId);
    if (streamingInfo.m_nLoadState == LOADSTATE_NOT_LOADED)
        return;

    if (streamingInfo.IsLoaded()) {
        switch (GetModelType(modelId)) {
            case eModelType::DFF: {
                CBaseModelInfo* modelInfo = CModelInfo::GetModelInfo(modelId);
                if (modelInfo) {
                    modelInfo->DeleteRwObject();
                }
                break;
            }
            case eModelType::TXD: {
                CTxdStore::RemoveTxd(ModelIdToTXD(modelId));
                break;
            }
            case eModelType::COL: {
                CColStore::RemoveCol(ModelIdToCOL(modelId));
                break;
            }
            case eModelType::IPL: {
                CIplStore::RemoveIpl(ModelIdToIPL(modelId));
                break;
            }
            case eModelType::DAT: {
              //  ThePaths.UnLoadPathFindData(ModelIdToDAT(modelId));
                break;
            }
            case eModelType::IFP: {
                CAnimManager::RemoveAnimBlock(ModelIdToIFP(modelId));
                break;
            }
            case eModelType::SCM: {
             //   CTheScripts::StreamedScripts.RemoveStreamedScriptFromMemory(ModelIdToSCM(modelId));
                break;
            }
            default:
                break;
        }
        size_t freedBytes = STREAMING_SECTOR_SIZE * streamingInfo.GetCdSize();
        if (ms_memoryUsed >= freedBytes) {
            ms_memoryUsed -= freedBytes;
        } else {
            ms_memoryUsed = 0;
        }
    }

    if (streamingInfo.InList()) {
        if (streamingInfo.IsRequested()) {
            if (ms_numModelsRequested > 0)
                ms_numModelsRequested--;
            if (streamingInfo.IsPriorityRequest()) {
                streamingInfo.ClearFlags(STREAMING_PRIORITY_REQUEST);
                if (ms_numPriorityRequests > 0)
                    ms_numPriorityRequests--;
            }
        }
        streamingInfo.RemoveFromList();
    } else if (streamingInfo.IsBeingRead()) {
        for (auto& ch : ms_channel) {
            for (auto& mId : ch.modelIds) {
                if (mId == modelId) {
                    mId = MODEL_INVALID;
                }
            }
        }
    }

    if (streamingInfo.IsLoadingFinishing()) {
        switch (GetModelType(modelId)) {
            case eModelType::DFF:
                RpClumpGtaCancelStream();
                break;
            case eModelType::TXD:
                CTxdStore::RemoveTxd(ModelIdToTXD(modelId));
                break;
            case eModelType::COL:
                CColStore::RemoveCol(ModelIdToCOL(modelId));
                break;
            case eModelType::IPL:
                CIplStore::RemoveIpl(ModelIdToIPL(modelId));
                break;
            case eModelType::IFP:
                CAnimManager::RemoveAnimBlock(ModelIdToIFP(modelId));
                break;
            case eModelType::SCM:
             //   CTheScripts::StreamedScripts.RemoveStreamedScriptFromMemory(ModelIdToSCM(modelId));
                break;
            default:
                break;
        }
    }

    streamingInfo.m_nLoadState = LOADSTATE_NOT_LOADED;
}

void CStreaming::RemoveBigBuildings() {
}

void CStreaming::RemoveBuildingsNotInArea(eAreaCodes areaCode) {
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x002D5328 + 1 : 0x3979AC), areaCode);
}

void CStreaming::InjectHooks() {

    CHook::Write(g_libGTASA + (VER_x32 ? 0x677D04 : 0x84DA38), &ms_pEndRequestedList);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x6766C0 : 0x84ADF0), &ms_pStartRequestedList);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x678458 : 0x84E8D8), &ms_pEndLoadedList);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x677238 : 0x84C4B8), &ms_startLoadedList);

    CHook::Write(g_libGTASA + (VER_x32 ? 0x676464 : 0x84A938), &ms_bEnableRequestListPurge);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x6767DC : 0x84B028), &ms_disableStreaming);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x67832C : 0x84E680), &ms_channel);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x676280 : 0x84A580), &ms_numModelsRequested);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x678E40 : 0x84FCB0), &ms_numPriorityRequests);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x677D50 : 0x84DAD0), &ms_bLoadingBigModel);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x676CE0 : 0x84BA20), &ms_channelError);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x676214 : 0x84A4A8), &ms_pStreamingBuffer);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x67962C : 0x850C78), &ms_streamingBufferSize);

    CHook::Write(g_libGTASA + (VER_x32 ? 0x00679EB4 : 0x851D80), &CStreaming::ms_memoryUsed);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x006791EC : 0x850408), &CStreaming::ms_memoryAvailable);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x006795A4 : 0x850B68), &CStreaming::desiredNumVehiclesLoaded);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x00676AB8 : 0x84B5D0), &CStreaming::ms_files);

    CHook::Write(g_libGTASA + (VER_x32 ? 0x00677564 : 0x84CB10), &CStreaming::ms_rwObjectInstances);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x00677DD0 : 0x84DBD0), &CStreaming::ms_aInfoForModel);

    CHook::Redirect("_ZN10CStreaming13InitImageListEv", &CStreaming::InitImageList);
    CHook::Redirect("_ZN10CStreaming12MakeSpaceForEi", &CStreaming::MakeSpaceFor);
}

int CStreaming::AddImageToList(char const* pFileName, bool bNotPlayerImg) {
    if (!pFileName || !pFileName[0]) return -1;

    // find a free slot
    std::int32_t fileIndex = 0;
    for (; fileIndex < TOTAL_IMG_ARCHIVES; fileIndex++) {
        if (!ms_files[fileIndex].m_szName[0])
            break;
    }

    if (fileIndex >= TOTAL_IMG_ARCHIVES) {
        return -1;
    }

    // free slot found, load the IMG file
    strncpy(ms_files[fileIndex].m_szName, pFileName, sizeof(ms_files[fileIndex].m_szName) - 1);
    ms_files[fileIndex].m_szName[sizeof(ms_files[fileIndex].m_szName) - 1] = '\0';
    ms_files[fileIndex].m_StreamHandle = CdStreamOpen(pFileName);
    ms_files[fileIndex].m_bNotPlayerImg = bNotPlayerImg;
    return fileIndex;
}

void CStreaming::InitImageList() {
    for (int i = 0; i < RESOURCE_ID_TOTAL; i++) {
        ms_aInfoForModel[i].Init();
    }
    for (auto & ms_file : ms_files) {
        ms_file.m_szName[0] = 0;
        ms_file.m_StreamHandle = 0;
    }

    ms_pStartRequestedList = &ms_aInfoForModel[RESOURCE_ID_REQUEST_LIST_START];
    ms_pEndRequestedList = &ms_aInfoForModel[RESOURCE_ID_REQUEST_LIST_END];
    ms_startLoadedList = &ms_aInfoForModel[RESOURCE_ID_LOADED_LIST_START];
    ms_pEndLoadedList = &ms_aInfoForModel[RESOURCE_ID_LOADED_LIST_END];

    ms_pStartRequestedList->m_nNextIndex = RESOURCE_ID_REQUEST_LIST_END;
    ms_pStartRequestedList->m_nPrevIndex = -1;
    ms_pEndRequestedList->m_nNextIndex = -1;
    ms_pEndRequestedList->m_nPrevIndex = RESOURCE_ID_REQUEST_LIST_START;

    ms_startLoadedList->m_nNextIndex = RESOURCE_ID_LOADED_LIST_END;
    ms_startLoadedList->m_nPrevIndex = -1;
    ms_pEndLoadedList->m_nNextIndex = -1;
    ms_pEndLoadedList->m_nPrevIndex = RESOURCE_ID_LOADED_LIST_START;

    CStreaming::AddImageToList("TEXDB\\GTA3.IMG", true);
    CStreaming::AddImageToList("TEXDB\\GTA_INT.IMG", true);
    CStreaming::AddImageToList("TEXDB\\SAMP.IMG", true);
    CStreaming::AddImageToList("TEXDB\\SAMPCOL.IMG", true);
}

// Request a given model to be loaded.
// Can be called on an already requested model to add `PRIORITY_REQUEST` flag
void CStreaming::RequestModel(int32 modelId, int32 streamingFlags) {
    if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL) return;
    CStreamingInfo& info = GetInfo(modelId);

    switch (info.m_nLoadState) {
        case eStreamingLoadState::LOADSTATE_NOT_LOADED:
            break;

        case eStreamingLoadState::LOADSTATE_REQUESTED: {
            // Model already requested, just set priority request flag if not set already
            if ((streamingFlags & STREAMING_PRIORITY_REQUEST) && !info.IsPriorityRequest())
            {
                ++ms_numPriorityRequests;
                info.SetFlags(STREAMING_PRIORITY_REQUEST);
            }
            break;
        }

        default: {
            streamingFlags &= ~STREAMING_PRIORITY_REQUEST; // Remove flag otherwise
            break;
        }
    }
    info.SetFlags(streamingFlags);

    switch (info.m_nLoadState) {
        case eStreamingLoadState::LOADSTATE_LOADED: {
            if (info.InList()) {
                info.RemoveFromList();
                if (IsModelDFF(modelId)) {
                    auto mi = CModelInfo::GetModelInfo(modelId);
                    if (mi) {
                        switch (mi->GetModelType()) {
                            case MODEL_INFO_PED:
                            case MODEL_INFO_VEHICLE: {
                                return;
                            }
                            default:
                                break;
                        }
                    }
                }

                if (ms_startLoadedList && !info.IsMissionOrGameRequired())
                    info.AddToList(ms_startLoadedList);
            }
            break;
        }
        case eStreamingLoadState::LOADSTATE_READING:
        case eStreamingLoadState::LOADSTATE_REQUESTED:
        case eStreamingLoadState::LOADSTATE_FINISHING:
            break;

        case eStreamingLoadState::LOADSTATE_NOT_LOADED: {
            switch (GetModelType(modelId)) {
                case eModelType::TXD: { // Request parent (if any) TXD
                    int32 txdSlot = ModelIdToTXD(modelId);
                    if (txdSlot >= 0 && txdSlot < TOTAL_TXD_MODEL_IDS) {
                        if (CTxdStore::GetTxd(txdSlot) != 0) {
                            info.m_nLoadState = LOADSTATE_LOADED;
                            return;
                        }
                    }
                    break;
                }
                case eModelType::DFF: { // Request TXD and (if any) IFP
                    CBaseModelInfo* modelInfo = CModelInfo::GetModelInfo(modelId);
                    if (modelInfo) {
                        const int32 animFileIndex = modelInfo->GetAnimFileIndex();
                        if (animFileIndex != -1) {
                            int32 ifpModelId = IFPToModelId(animFileIndex);
                            if (ifpModelId >= 0 && ifpModelId < RESOURCE_ID_TOTAL) {
                                RequestModel(ifpModelId, STREAMING_KEEP_IN_MEMORY);
                            }
                        }
                    }
                    break;
                }
                default:
                    break;
            }
            if (ms_pStartRequestedList) {
                info.AddToList(ms_pStartRequestedList);
            }

            ++ms_numModelsRequested;
            if (streamingFlags & STREAMING_PRIORITY_REQUEST)
                ++ms_numPriorityRequests;

            info.SetFlags(streamingFlags);
            info.m_nLoadState = LOADSTATE_REQUESTED;
            break;
        }
    }
}

void CStreaming::AddLodsToRequestList(const CVector* point, int32 streamingFlags) {
    if (!point) return;
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x2D0C00 + 1 : 0x392B6C), point, streamingFlags);
}

void CStreaming::AddModelsToRequestList(const CVector* point, int32 streamingFlags) {
    if (!point) return;
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x2D0900 + 1 : 0x392874), point, streamingFlags);
}

#include "Textures/TextureDatabaseRuntime.h"
extern CNetGame *pNetGame;

void CStreaming::Update() {

    static uint32_t s_lastDiagTick = 0;
    uint32_t nowTick = GetTickCount();
    if (nowTick - s_lastDiagTick > 3000) {
        s_lastDiagTick = nowTick;
        FLog("STREAM_DIAG | memUsed=%u | memAvail=%u | req=%d | disabled=%d",
            ms_memoryUsed,
            ms_memoryAvailable,
            ms_numModelsRequested,
            ms_disableStreaming ? 1 : 0);
    }

    if (CTimer::GetIsPaused())
        return;

    if (!CStreaming::GetInfo(MODEL_MALE01).IsLoaded()) {
        RequestModel(MODEL_MALE01, STREAMING_KEEP_IN_MEMORY);
        CStreaming::LoadAllRequestedModels(false);
    }
    CBaseModelInfo* pMaleInfo = CModelInfo::GetModelInfo(MODEL_MALE01);
    if (pMaleInfo) {
        pMaleInfo->m_nRefCount = 999;
    }

    if (CTimer::m_snTimeInMillisecondsNonClipped % 100 == 0)
        RemoveLeastUsedModel(STREAMING_KEEP_IN_MEMORY);

    static double previousTime{};
    const double currentTimeInSeconds = CTimer::m_snTimeInMillisecondsNonClipped / 1000.0;
    const double deltaTime = currentTimeInSeconds - previousTime;
    previousTime = currentTimeInSeconds;
    const double clampedDeltaTime = std::min(0.1, deltaTime);
    TextureDatabaseRuntime::UpdateStreaming(clampedDeltaTime, true);

    CCamera& TheCamera = *reinterpret_cast<CCamera*>(g_libGTASA + (VER_x32 ? 0x00951FA8 : 0xBBA8D0));

    const auto& camPos = TheCamera.GetPosition();
    const float fCamDistanceToGroundZ = camPos.z - TheCamera.CalculateGroundHeight(eGroundHeightType::ENTITY_BB_BOTTOM);
    if (!ms_disableStreaming && !CRenderer::m_loadingPriority) {
        if (fCamDistanceToGroundZ >= 50.0f) {
            if (CGame::CanSeeOutSideFromCurrArea()) {
                AddLodsToRequestList(&camPos, 0);
            }
        }
        else if (CRenderer::ms_bRenderOutsideTunnels) {
            AddModelsToRequestList(&camPos, 0);
        }
    }

    if (!pNetGame || !pNetGame->GetPlayerPool())
        return;

    auto pLocalPlayer = pNetGame->GetPlayerPool()->GetLocalPlayer();
    if (!pLocalPlayer)
        return;

    auto pPlayerPed = pLocalPlayer->GetPlayerPed();
    if (!pPlayerPed)
        return;

    auto pLocalPed = pPlayerPed->m_pPed;
    if (!pLocalPed)
        return;

    const CVector& playerPos = pLocalPed->GetPosition();
    CVector targetPos = playerPos;
    if (pLocalPlayer->IsSpectating() || !pLocalPlayer->m_bIsActive || (playerPos.x == 0.0f && playerPos.y == 0.0f)) {
        targetPos = camPos;
    }

    LoadRequestedModels();

    if (pLocalPed->IsInVehicle() && pLocalPed->pVehicle) {
        CVehicleGTA* remoteVehicle = pLocalPed->pVehicle;

        CColStore::AddCollisionNeededAtPosn(&targetPos);
        CIplStore::AddIplsNeededAtPosn(&targetPos);

        const auto& removeVehiclePos = remoteVehicle->GetPosition();
        CColStore::LoadCollision(&removeVehiclePos, false);
        CColStore::EnsureCollisionIsInMemory(&removeVehiclePos);
        CIplStore::LoadIpls(&removeVehiclePos, false);
        CIplStore::EnsureIplsAreInMemory(&removeVehiclePos);
    }
    else {
        CColStore::LoadCollision(&targetPos, false);
        CColStore::EnsureCollisionIsInMemory(&targetPos);
        CIplStore::LoadIpls(&targetPos, false);
        CIplStore::EnsureIplsAreInMemory(&targetPos);
    }

    if (ms_bEnableRequestListPurge) {
        PurgeRequestList();
    }
}

// Call `RemoveModel` on all models in the request list except
// those ones which have either `KEEP_IN_MEMORY` or `PRIORITY_REQUEST` flag(s) set.
void CStreaming::PurgeRequestList() {
    if (!ms_pEndRequestedList || !ms_pStartRequestedList) return;

    auto info = ms_pEndRequestedList->GetPrev();
    while (info && info != ms_pStartRequestedList) {
        auto prev = info->GetPrev();
        const auto modelId = GetModelFromInfo(info);
        if (modelId >= 0 && modelId < RESOURCE_ID_TOTAL) {
            if (!info->IsRequiredToBeKept() && !info->IsPriorityRequest()) {
                RemoveModel(modelId);
            }
        }
        info = prev;
    }
}

void CStreaming::LoadRequestedModels() {
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x2D2104 + 1 : 0x394008));
}

void CStreaming::LoadAllRequestedModels(bool bOnlyPriorityRequests) {
    static bool m_bLoadingAllRequestedModels{};

    if (m_bLoadingAllRequestedModels) {
        return;
    }
    m_bLoadingAllRequestedModels = true;

    FlushChannels();

    auto numModelsToLoad = std::max(10, 2 * ms_numModelsRequested);
    int32 chIdx = 0;
    while (true) {
        const tStreamingChannel& ch1 = ms_channel[0];
        const tStreamingChannel& ch2 = ms_channel[1];

        if ((IsRequestListEmpty() && ch1.IsIdle() && ch2.IsIdle())
            || numModelsToLoad <= 0
                ) {
            break;
        }

        if (ms_bLoadingBigModel) {
            chIdx = 0;
        }

        auto& currCh = ms_channel[chIdx];

        if (!currCh.IsIdle()) {
            CdStreamSync(chIdx);
            currCh.iLoadingLevel = 100;
        }
        if (currCh.IsReading()) {
            ProcessLoadingChannel(chIdx);
            if (currCh.IsStarted())
                ProcessLoadingChannel(chIdx);
        }
        if (bOnlyPriorityRequests && ms_numPriorityRequests == 0)
            break;

        if (!ms_bLoadingBigModel) {
            const auto other = 1 - chIdx;
            if (ms_channel[other].IsIdle()) {
                RequestModelStream(other);
            }

            if (currCh.IsIdle() && !ms_bLoadingBigModel) {
                RequestModelStream(chIdx);
            }
        }

        if (ch1.IsIdle() && ch2.IsIdle())
            break;

        chIdx = 1 - chIdx;
        --numModelsToLoad;
    }
    FlushChannels();
    m_bLoadingAllRequestedModels = false;
}

int32 CStreaming::GetNextFileOnCd(uint32 streamLastPosn, bool bNotPriority) {
    if (!ms_pStartRequestedList || !ms_pEndRequestedList)
        return MODEL_INVALID;

    uint32 nextRequestModelPos    = UINT32_MAX;
    uint32 firstRequestModelCdPos = UINT32_MAX;
    int32  firstRequestModelId    = MODEL_INVALID;
    int32  nextRequestModelId     = MODEL_INVALID;

    for (auto info = ms_pStartRequestedList->GetNext(); info && info != ms_pEndRequestedList; info = info->GetNext()) {
        const auto modelId = GetModelFromInfo(info);
        if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL)
            continue;

        if (bNotPriority && ms_numPriorityRequests != 0 && !info->IsPriorityRequest())
            continue;

        switch (GetModelType(modelId)) {
            case eModelType::DFF: {
                CBaseModelInfo* modelInfo = CModelInfo::GetModelInfo(modelId);
                if (modelInfo) {
                    const int32 animFileIndex = modelInfo->GetAnimFileIndex();
                    if (animFileIndex != -1) {
                        const int32 animModelId = IFPToModelId(animFileIndex);
                        if (animModelId >= 0 && animModelId < RESOURCE_ID_TOTAL) {
                            if (!GetInfo(animModelId).IsLoadedOrBeingRead()) {
                                RequestModel(animModelId, STREAMING_KEEP_IN_MEMORY);
                                continue;
                            }
                        }
                    }
                }
                break;
            }
            default:
                break;
        }

        const uint32 modelCdPos = GetInfo(modelId).GetCdPosn();
        if (modelCdPos < firstRequestModelCdPos) {
            firstRequestModelCdPos = modelCdPos;
            firstRequestModelId = modelId;
        }

        if (modelCdPos < nextRequestModelPos && modelCdPos >= streamLastPosn) {
            nextRequestModelPos = modelCdPos;
            nextRequestModelId = modelId;
        }
    }

    const int32 nextModelId = nextRequestModelId == MODEL_INVALID ? firstRequestModelId : nextRequestModelId;
    if (nextModelId != MODEL_INVALID || ms_numPriorityRequests == 0)
        return nextModelId;

    ms_numPriorityRequests = 0;
    return MODEL_INVALID;
}

// Starts reading at most 16 models at a time.
// Removes all unused (if not IsRequiredToBeKept()) IFP/TXDs models as well.
void CStreaming::RequestModelStream(int32 chIdx) {
    if (chIdx < 0 || chIdx >= 2) return;

    int32 modelId = GetNextFileOnCd(CdStreamGetLastPosn(), true);
    if (modelId == MODEL_INVALID || modelId < 0 || modelId >= RESOURCE_ID_TOTAL)
        return;

    tStreamingChannel& ch = ms_channel[chIdx];
    size_t posn = 0;
    size_t nThisModelSizeInSectors = 0;
    CStreamingInfo* streamingInfo = &GetInfo(modelId);

    while (streamingInfo && !streamingInfo->IsRequiredToBeKept()) {
        if (IsModelIFP(modelId)) {
            if (AreAnimsUsedByRequestedModels(ModelIdToIFP(modelId)))
                break;
        } else {
            break;
        }

        RemoveModel(modelId);

        streamingInfo->GetCdPosnAndSize(posn, nThisModelSizeInSectors);
        modelId = GetNextFileOnCd(posn + nThisModelSizeInSectors, true);
        if (modelId == MODEL_INVALID || modelId < 0 || modelId >= RESOURCE_ID_TOTAL)
            return;
        streamingInfo = &GetInfo(modelId);
    }

    if (!streamingInfo) return;
    streamingInfo->GetCdPosnAndSize(posn, nThisModelSizeInSectors);

    if (nThisModelSizeInSectors > (size_t)ms_streamingBufferSize) {
        if (chIdx == 1 || !ms_channel[1].IsIdle())
            return;
        ms_bLoadingBigModel = true;
    }

    uint32 nSectorsToRead = 0;
    bool isPreviousLargeishBigOrVeh = false;
    bool isPreviousModelPed = false;

    uint32 i = 0;
    for (; i < std::size(ch.modelIds); i++) {
        if (modelId == MODEL_INVALID || modelId < 0 || modelId >= RESOURCE_ID_TOTAL) {
            break;
        }
        streamingInfo = &GetInfo(modelId);
        if (!streamingInfo) break;

        if (!streamingInfo->IsRequested())
            break;

        if (streamingInfo->GetCdSize())
            nThisModelSizeInSectors = streamingInfo->GetCdSize();

        const bool isThisModelLargeish = nThisModelSizeInSectors > 200;

        if (ms_numPriorityRequests && !streamingInfo->IsPriorityRequest())
            break;

        CBaseModelInfo* mi = CModelInfo::GetModelInfo(modelId);
        if (IsModelDFF(modelId)) {
            if (!mi) break;
            if (isPreviousModelPed && mi->GetModelType() == MODEL_INFO_PED)
                break;

            if (isPreviousLargeishBigOrVeh && mi->GetModelType() == MODEL_INFO_VEHICLE)
                break;

            const int32 animFileIndex = mi->GetAnimFileIndex();
            if (animFileIndex != -1) {
                const int32 animModelId = IFPToModelId(animFileIndex);
                if (animModelId >= 0 && animModelId < RESOURCE_ID_TOTAL) {
                    if (!GetInfo(animModelId).IsLoadedOrBeingRead())
                        break;
                }
            }
        } else {
            if (isPreviousLargeishBigOrVeh && isThisModelLargeish)
                break;
        }

        ch.modelStreamingBufferOffsets[i] = nSectorsToRead;
        ch.modelIds[i] = modelId;

        if (i > 0) {
            if (nSectorsToRead + nThisModelSizeInSectors > (size_t)ms_streamingBufferSize) {
                break;
            }
        }
        nSectorsToRead += nThisModelSizeInSectors;

        if (IsModelDFF(modelId) && mi) {
            switch (mi->GetModelType()) {
                case ModelInfoType::MODEL_INFO_PED:
                    isPreviousModelPed = true;
                    break;
                case ModelInfoType::MODEL_INFO_VEHICLE:
                    isPreviousLargeishBigOrVeh = true;
                    break;
                default:
                    break;
            }
        } else {
            if (isThisModelLargeish)
                isPreviousLargeishBigOrVeh = true;
        }

        {
            streamingInfo->m_nLoadState = LOADSTATE_READING;
            streamingInfo->RemoveFromList();
            if (ms_numModelsRequested > 0)
                ms_numModelsRequested--;
            if (streamingInfo->IsPriorityRequest()) {
                streamingInfo->ClearFlags(STREAMING_PRIORITY_REQUEST);
                if (ms_numPriorityRequests > 0)
                    ms_numPriorityRequests--;
            }
        }

        modelId = streamingInfo->m_nNextIndexOnCd;
    }

    for (auto j = i; j < std::size(ch.modelIds); j++) {
        ch.modelIds[j] = MODEL_INVALID;
    }

    if (ms_pStreamingBuffer[chIdx]) {
        CdStreamRead(chIdx, ms_pStreamingBuffer[chIdx], posn, nSectorsToRead);
    }
    ch.LoadStatus = eChannelState::READING;
    ch.iLoadingLevel = 0;
    ch.sectorCount = nSectorsToRead;
    ch.offsetAndHandle = posn;
    ch.totalTries = 0;

    bool& m_bModelStreamNotLoaded = *reinterpret_cast<bool*>(g_libGTASA + (VER_x32 ? 0x792FBC : 0x972E80));
    if (m_bModelStreamNotLoaded)
        m_bModelStreamNotLoaded = false;
}

// If the channel is done reading (`CdStreamGetStatus(chIdx)` == READING_SUCCESS) then loads all the read models
// using either `ConvertBufferToObject` or `FinishLoadingLargeFile` (in case of big models)
bool CStreaming::ProcessLoadingChannel(int32 chIdx) {
    if (chIdx < 0 || chIdx >= 2) return false;
    tStreamingChannel& ch = ms_channel[chIdx];

    const eCdStreamStatus streamStatus = CdStreamGetStatus(chIdx);
    switch (streamStatus) {
        case eCdStreamStatus::READING_SUCCESS:
            break;

        case eCdStreamStatus::READING:
        case eCdStreamStatus::WAITING_TO_READ:
            return false;

        case eCdStreamStatus::READING_FAILURE: {
            ch.m_nCdStreamStatus = streamStatus;
            ch.LoadStatus = eChannelState::ERR;

            if (ms_channelError != -1)
                return false;

            ms_channelError = chIdx;
            RetryLoadFile(chIdx);

            return true;
        }
    }

    const bool isStarted = ch.IsStarted();
    ch.LoadStatus = eChannelState::IDLE;
    if (isStarted) {
        auto bufferOffset = ch.modelStreamingBufferOffsets[0];
        if (ms_pStreamingBuffer[chIdx]) {
            auto* pFileContents = reinterpret_cast<uint8*>(&ms_pStreamingBuffer[chIdx][STREAMING_SECTOR_SIZE * bufferOffset]);
            if (ch.modelIds[0] >= 0 && ch.modelIds[0] < RESOURCE_ID_TOTAL) {
                FinishLoadingLargeFile(pFileContents, ch.modelIds[0]);
            }
        }
        ch.modelIds[0] = MODEL_INVALID;
    } else {
        for (uint32 i = 0u; i < std::size(ch.modelIds); i++) {
            const int32 modelId = ch.modelIds[i];
            if (modelId == MODEL_INVALID || modelId < 0 || modelId >= RESOURCE_ID_TOTAL)
                continue;

            CBaseModelInfo* baseModelInfo = CModelInfo::GetModelInfo(modelId);
            CStreamingInfo& info = GetInfo(modelId);

            if (!IsModelDFF(modelId)
                || !baseModelInfo
                || baseModelInfo->GetModelType() != MODEL_INFO_VEHICLE
                || info.IsMissionOrGameRequired()
                    ) {
                if (!IsModelIPL(modelId)) {
                    MakeSpaceFor(info.GetCdSize() * STREAMING_SECTOR_SIZE);
                }
                const auto bufferOffsetInSectors = ch.modelStreamingBufferOffsets[i];
                if (ms_pStreamingBuffer[chIdx]) {
                    auto* fileBuffer = reinterpret_cast <uint8*> (&ms_pStreamingBuffer[chIdx][STREAMING_SECTOR_SIZE * bufferOffsetInSectors]);

                    ConvertBufferToObject(fileBuffer, modelId);
                }

                if (info.IsLoadingFinishing()) {
                    ch.LoadStatus = eChannelState::STARTED;
                    ch.modelStreamingBufferOffsets[i] = bufferOffsetInSectors;
                    ch.modelIds[i] = modelId;
                    if (i == 0)
                        continue;
                }
                ch.modelIds[i] = MODEL_INVALID;
            } else {
                const int32 modelTxdIdx = baseModelInfo ? baseModelInfo->m_nTxdIndex : -1;
                RemoveModel(modelId);

                if (info.IsMissionOrGameRequired()) {
                    RequestModel(modelId, info.GetFlags());
                } else if (modelTxdIdx >= 0 && !CTxdStore::GetNumRefs(modelTxdIdx))
                    RemoveTxdModel(modelTxdIdx);
            }
        }
    }

    if (ms_bLoadingBigModel) {
        if (!ch.IsStarted()) {
            ms_bLoadingBigModel = false;
            for (auto& id : ms_channel[1].modelIds) {
                id = MODEL_INVALID;
            }
        }
    }

    return true;
}

bool CStreaming::ConvertBufferToObject(uint8* fileBuffer, int32 modelId) {
    if (!fileBuffer || modelId < 0 || modelId >= RESOURCE_ID_TOTAL) return false;
    return CHook::CallFunction<bool>(g_libGTASA + (VER_x32 ? 0x2D2FD0 + 1 : 0x395114), fileBuffer, modelId);
}

void CStreaming::FinishLoadingLargeFile(uint8* pFileBuffer, int32 modelId) {
    if (!pFileBuffer || modelId < 0 || modelId >= RESOURCE_ID_TOTAL) return;
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x2D36B0 + 1 : 0x395948), pFileBuffer, modelId);
}

void CStreaming::RetryLoadFile(int32 chIdx) {
    if (chIdx < 0 || chIdx >= 2) return;
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x2D2314 + 1 : 0x394220), chIdx);
}

void CStreaming::MakeSpaceFor(size_t memoryToCleanInBytes) {
    if (ms_memoryAvailable <= memoryToCleanInBytes) {
        size_t lastmemused = ms_memoryUsed;
        while (ms_memoryUsed > 0) {
            lastmemused = ms_memoryUsed;
            if (!RemoveLeastUsedModel(0) || lastmemused == ms_memoryUsed) {
                return;
            }
        }
        return;
    }
    size_t targetMemory = ms_memoryAvailable - memoryToCleanInBytes;
    size_t lastmemused = ms_memoryUsed;
    while (ms_memoryUsed >= targetMemory) {
        lastmemused = ms_memoryUsed;
        if (!RemoveLeastUsedModel(0) || lastmemused == ms_memoryUsed) {
            return;
        }
    }
}

void CStreaming::DeleteRwObjectsBehindCamera(size_t memoryToCleanInBytes) {
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x002D5CD8 + 1 : 0x3984F0), memoryToCleanInBytes);
}

bool CStreaming::DeleteLeastUsedEntityRwObject(bool bNotOnScreen, int32 streamingFlags) {
    return CHook::CallFunction<bool>(g_libGTASA + (VER_x32 ? 0x2D5A80 + 1 : 0x39825C), bNotOnScreen, streamingFlags);
}

bool CStreaming::RemoveLeastUsedModel(int32 streamingFlags) {
    if (!ms_pEndLoadedList || !ms_startLoadedList) return false;

    auto streamingInfo = ms_pEndLoadedList->GetPrev();
    for (; streamingInfo && streamingInfo != ms_startLoadedList; streamingInfo = streamingInfo->GetPrev()) {
        const auto modelId = GetModelFromInfo(streamingInfo);
        if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL) continue;

        if (!streamingInfo->AreAnyFlagsSetOutOf(streamingFlags)) {
            switch (GetModelType(modelId)) {
                case eModelType::DFF: {
                    auto mi = CModelInfo::GetModelInfo(modelId);
                    if (!mi || !mi->m_nRefCount) {
                        RemoveModel(modelId);
                        return true;
                    }
                    break;
                }
                case eModelType::IFP: {
                    const auto animBlockId = ModelIdToIFP(modelId);
                    if (animBlockId >= 0) {
                        if (!CAnimManager::GetNumRefsToAnimBlock(animBlockId) && !AreAnimsUsedByRequestedModels(animBlockId)) {
                            RemoveModel(modelId);
                            return true;
                        }
                    }
                    break;
                }
                default:
                    break;
            }
        }
    }

    CCamera& TheCamera = *reinterpret_cast<CCamera*>(g_libGTASA + (VER_x32 ? 0x00951FA8 : 0xBBA8D0));
    if (TheCamera.GetPosition().z - TheCamera.CalculateGroundHeight(eGroundHeightType::ENTITY_BB_BOTTOM) <= 50.0f){
        return DeleteLeastUsedEntityRwObject(false, streamingFlags);
    }
    return false;
}

bool CStreaming::HasVehicleUpgradeLoaded(int32 modelId) {
    if (modelId < 0 || modelId >= RESOURCE_ID_TOTAL) return false;
    return CHook::CallFunction<bool>(g_libGTASA + (VER_x32 ? 0x002D2F74 + 1 : 0x395098), modelId);
}

CLink<CEntityGTA*>* CStreaming::AddEntity(CEntityGTA* entity) {
    if (!entity) return nullptr;

    switch (entity->GetType()) {
        case ENTITY_TYPE_PED:
        case ENTITY_TYPE_VEHICLE:
            return nullptr;
        default:
            break;
    }

    auto l = ms_rwObjectInstances.Insert(entity);
    if (!l) {
        for (auto it = ms_rwObjectInstances.GetTailLink().prev; it != &ms_rwObjectInstances.GetHeadLink(); it = it->prev) {
            const auto e = it->data;

            if (e && !e->m_bImBeingRendered && !e->m_bStreamingDontDelete) {
                e->DeleteRwObject();
                break;
            }
        }

        l = ms_rwObjectInstances.Insert(entity);
    }
    return l;
}

char *CStreaming::GetModelCDName(int32 index) {
    if (index < 0 || index >= RESOURCE_ID_TOTAL) return nullptr;
    return CHook::CallFunction<char*>(g_libGTASA + (VER_x32 ? 0x2CF5D0 + 1 : 0x391320), index);
}
