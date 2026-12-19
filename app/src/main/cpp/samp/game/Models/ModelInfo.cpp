#include "ModelInfo.h"
#include "../vendor/armhook/patch.h"
#include "log.h"

static void (*orig_ModelInfo_Initialise)() = nullptr;
static CBaseModelInfo* (*orig_AddTimeModel)(int) = nullptr;

CVehicleModelInfo* CModelInfo::AddVehicleModel(int index)
{
    auto& pInfo = CModelInfo::ms_vehicleModelInfoStore.AddItem();
    memset(&pInfo, 0, sizeof(CVehicleModelInfo));

    // Call native constructor
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x386E98 + 1 : 0x45DF50), &pInfo);

    if (!pInfo.m_pVehicleStruct) {
        pInfo.m_pVehicleStruct = new CVehicleModelInfo::CVehicleStructure();
    }

    // Call native Init() explicitly AFTER m_pVehicleStruct is allocated
    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x389108 + 1 : 0x460B38), &pInfo);

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

CPedModelInfo* CModelInfo::AddPedModel(int index)
{
    auto& pInfo = CModelInfo::ms_pedModelInfoStore.AddItem();
    memset(&pInfo, 0, sizeof(CPedModelInfo));

    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x384FD8 + 1 : 0x45B3BC), &pInfo);
    pInfo.vtable = g_libGTASA + (VER_x32 ? 0x00667658 : 0x82F310);

    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x38520A + 1 : 0x45B720), &pInfo);

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

CDamageAtomicModelInfo* CModelInfo::AddDamageAtomicModel(int32 index)
{
    return CHook::CallFunction<CDamageAtomicModelInfo*>(g_libGTASA + (VER_x32 ? 0x00385F94 + 1 : 0x45C994), index);
}

#include "game/Collision/ColModel.h"

static CColModel g_dummyColModel;
static bool g_dummyColModelInit = false;

CColModel* GetDummyColModel() {
    if (!g_dummyColModelInit) {
        g_dummyColModel.m_boundBox.m_vecMin = CVector(-100.0f, -100.0f, -100.0f);
        g_dummyColModel.m_boundBox.m_vecMax = CVector(100.0f, 100.0f, 100.0f);
        g_dummyColModel.m_boundSphere.m_vecCenter = CVector(0.0f, 0.0f, 0.0f);
        g_dummyColModel.m_boundSphere.m_fRadius = 100.0f;
        g_dummyColModel.m_bIsActive = false;
        g_dummyColModel.m_pColData = nullptr;
        g_dummyColModelInit = true;
    }
    return &g_dummyColModel;
}

CAtomicModelInfo* CModelInfo::AddAtomicModel(int index)
{
    auto& pInfo = ms_atomicModelInfoStore.AddItem();
    memset(&pInfo, 0, sizeof(CAtomicModelInfo));

    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x384FD8 + 1 : 0x45B3BC), &pInfo);
    pInfo.vtable = g_libGTASA + (VER_x32 ? 0x00667444 : 0x82EEE8);

    CHook::CallFunction<void>(g_libGTASA + (VER_x32 ? 0x3849BC + 1 : 0x45AB74), &pInfo);

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

CBaseModelInfo* CModelInfo::AddTimeModel(int index)
{
    CBaseModelInfo* pInfo = nullptr;
    if (orig_AddTimeModel) {
        pInfo = orig_AddTimeModel(index);
    }

    if (pInfo) {
        if (!pInfo->m_pColModel) {
            pInfo->m_pColModel = GetDummyColModel();
        }
        CModelInfo::SetModelInfo(index, pInfo);
    }
    return pInfo;
}

void CModelInfo::Initialise()
{
    memset(ms_modelInfoPtrs, 0, sizeof(ms_modelInfoPtrs));
    ms_atomicModelInfoStore.m_nCount = 0;
    ms_pedModelInfoStore.m_nCount = 0;
    ms_vehicleModelInfoStore.m_nCount = 0;

    if (orig_ModelInfo_Initialise) {
        orig_ModelInfo_Initialise();
    }
}

void CModelInfo::injectHooks()
{
    CHook::Write(g_libGTASA + (VER_x32 ? 0x676A34 : 0x84B4C8), &CModelInfo::ms_atomicModelInfoStore);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x6773CC : 0x84C7E0), &CModelInfo::ms_pedModelInfoStore);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x678C8C : 0x84F948), &CModelInfo::ms_vehicleModelInfoStore);
    CHook::Write(g_libGTASA + (VER_x32 ? 0x6796CC : 0x850DB8), &CModelInfo::ms_modelInfoPtrs);

    CHook::InlineHook("_ZN10CModelInfo10InitialiseEv", &CModelInfo::Initialise, &orig_ModelInfo_Initialise);
    CHook::Redirect("_ZN10CModelInfo11AddPedModelEi", &CModelInfo::AddPedModel);
    CHook::Redirect("_ZN10CModelInfo15AddVehicleModelEi", &CModelInfo::AddVehicleModel);
    CHook::Redirect("_ZN10CModelInfo14AddAtomicModelEi", &CModelInfo::AddAtomicModel);
    CHook::InlineHook("_ZN10CModelInfo12AddTimeModelEi", &CModelInfo::AddTimeModel, &orig_AddTimeModel);
}
