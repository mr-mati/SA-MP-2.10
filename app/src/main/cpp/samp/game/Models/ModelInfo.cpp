//
// Created by x1y2z on 07.03.2023.
//

#include "ModelInfo.h"
#include "../vendor/armhook/patch.h"
#include "log.h"
#include <new>

CVehicleModelInfo* CModelInfo::AddVehicleModel(int index)
{
    if (!ms_modelInfoPtrs) {
        ms_modelInfoPtrs = reinterpret_cast<CBaseModelInfo**>(g_libGTASA + (VER_x32 ? 0x6796CC : 0x850DB8));
    }
    if (ms_modelInfoPtrs && index >= 0 && index < NUM_MODEL_INFOS && ms_modelInfoPtrs[index] != nullptr) {
        return reinterpret_cast<CVehicleModelInfo*>(ms_modelInfoPtrs[index]);
    }

    auto& pInfo = CModelInfo::ms_vehicleModelInfoStore.AddItem();
    memset(&pInfo, 0, sizeof(CVehicleModelInfo));

    ((void(*)(CVehicleModelInfo*))(g_libGTASA + (VER_x32 ? 0x386E98 + 1 : 0x45DF50)))(&pInfo); // CVehicleModelInfo::CVehicleModelInfo();

    pInfo.vtable = g_libGTASA + (VER_x32 ? 0x006676A8 : 0x82F3B0);

    ((void(*)(CVehicleModelInfo*))(*(uintptr_t*)(pInfo.vtable + (VER_x32 ? 0x1C : 0x38))))(&pInfo); // Init()

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

CPedModelInfo* CModelInfo::AddPedModel(int index)
{
    if (!ms_modelInfoPtrs) {
        ms_modelInfoPtrs = reinterpret_cast<CBaseModelInfo**>(g_libGTASA + (VER_x32 ? 0x6796CC : 0x850DB8));
    }
    if (ms_modelInfoPtrs && index >= 0 && index < NUM_MODEL_INFOS && ms_modelInfoPtrs[index] != nullptr) {
        return reinterpret_cast<CPedModelInfo*>(ms_modelInfoPtrs[index]);
    }

    auto& pInfo = CModelInfo::ms_pedModelInfoStore.AddItem();
    memset(&pInfo, 0, sizeof(CPedModelInfo));

    ((void(*)(CPedModelInfo*))(g_libGTASA + (VER_x32 ? 0x00384FD8 + 1 : 0x45B3BC)))(&pInfo); // CBaseModelInfo::CBaseModelInfo();

    pInfo.vtable = g_libGTASA + (VER_x32 ? 0x00667658 : 0x82F310);

    ((void(*)(CPedModelInfo*))(*(uintptr_t*)(pInfo.vtable + (VER_x32 ? 0x1C : 0x38))))(&pInfo); // Init()

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

CDamageAtomicModelInfo* CModelInfo::AddDamageAtomicModel(int32 index)
{
    return CHook::CallFunction<CDamageAtomicModelInfo*>(g_libGTASA + (VER_x32 ? 0x00385F94 + 1 : 0x49BAE8), index);
}

CAtomicModelInfo* CModelInfo::AddAtomicModel(int index)
{
    if (!ms_modelInfoPtrs) {
        ms_modelInfoPtrs = reinterpret_cast<CBaseModelInfo**>(g_libGTASA + (VER_x32 ? 0x6796CC : 0x850DB8));
    }
    if (ms_modelInfoPtrs && index >= 0 && index < NUM_MODEL_INFOS && ms_modelInfoPtrs[index] != nullptr) {
        return reinterpret_cast<CAtomicModelInfo*>(ms_modelInfoPtrs[index]);
    }

    auto& pInfo = CModelInfo::ms_atomicModelInfoStore.AddItem();
    memset(&pInfo, 0, sizeof(CAtomicModelInfo));

    ((void(*)(CAtomicModelInfo*))(g_libGTASA + (VER_x32 ? 0x00384FD8 + 1 : 0x45B3BC)))(&pInfo); // CBaseModelInfo::CBaseModelInfo();

    pInfo.vtable = g_libGTASA + (VER_x32 ? 0x00667444 : 0x82EEE8);

    ((void(*)(CAtomicModelInfo*))(*(uintptr_t*)(pInfo.vtable + (VER_x32 ? 0x1C : 0x38))))(&pInfo); // Init()

    CModelInfo::SetModelInfo(index, &pInfo);
    return &pInfo;
}

void CModelInfo::Initialise() {
    if (!ms_modelInfoPtrs) {
        ms_modelInfoPtrs = reinterpret_cast<CBaseModelInfo**>(g_libGTASA + (VER_x32 ? 0x6796CC : 0x850DB8));
    }
}

void CModelInfo::injectHooks()
{
    ms_modelInfoPtrs = reinterpret_cast<CBaseModelInfo**>(g_libGTASA + (VER_x32 ? 0x6796CC : 0x850DB8));

    CHook::Redirect("_ZN10CModelInfo11AddPedModelEi", &CModelInfo::AddPedModel);
    CHook::Redirect("_ZN10CModelInfo15AddVehicleModelEi", &CModelInfo::AddVehicleModel);
    CHook::Redirect("_ZN10CModelInfo14AddAtomicModelEi", &CModelInfo::AddAtomicModel);
}
