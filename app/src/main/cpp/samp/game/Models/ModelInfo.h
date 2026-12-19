#pragma once

#include "PedModelInfo.h"
#include "AtomicModelInfo.h"
#include "VehicleModelInfo.h"
#include "game/Core/Store.h"
#include "game/constants.h"

class CColModel;
CColModel* GetDummyColModel();

class CModelInfo {
public:
    static constexpr int32 NUM_MODEL_INFOS = 30000;
    static inline CBaseModelInfo* ms_modelInfoPtrs[NUM_MODEL_INFOS];

    static void injectHooks();

    static constexpr int32_t NUM_PED_MODEL_INFOS = 315;
    static inline CStore<CPedModelInfo, NUM_PED_MODEL_INFOS> ms_pedModelInfoStore;

    static inline CStore<CAtomicModelInfo, 20000> ms_atomicModelInfoStore;

    static constexpr int32 NUM_VEHICLE_MODEL_INFOS = 270;
    static inline CStore<CVehicleModelInfo, NUM_VEHICLE_MODEL_INFOS> ms_vehicleModelInfoStore;

    static CPedModelInfo* AddPedModel(int index);
    static CAtomicModelInfo* AddAtomicModel(int index);
    static CDamageAtomicModelInfo* AddDamageAtomicModel(int32 index);
    static CVehicleModelInfo* AddVehicleModel(int index);
    static CBaseModelInfo* AddTimeModel(int index);

    static CBaseModelInfo* GetModelInfo(int index) {
        if (index < 0 || index >= NUM_MODEL_INFOS) return nullptr;
        return ms_modelInfoPtrs[index];
    }

    static auto GetPedModelInfo(int32_t index) {
        auto info = GetModelInfo(index);
        return info ? info->AsPedModelInfoPtr() : nullptr;
    }

    static auto GetVehicleModelInfo(int32_t index) {
        auto info = GetModelInfo(index);
        return info ? info->AsVehicleModelInfoPtr() : nullptr;
    }

    static void SetModelInfo(int index, CBaseModelInfo* pInfo) {
        if (index >= 0 && index < NUM_MODEL_INFOS) {
            if (pInfo && !pInfo->m_pColModel) {
                pInfo->m_pColModel = GetDummyColModel();
            }
            ms_modelInfoPtrs[index] = pInfo;
        }
    }

    static void Initialise();
};

class CColModel;
CColModel* GetDummyColModel();