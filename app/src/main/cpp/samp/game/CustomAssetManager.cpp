#include "CustomAssetManager.h"
#include "main.h"
#include "game/game.h"
#include "game/Models/ModelInfo.h"
#include "game/Core/KeyGen.h"
#include "game/TxdStore.h"
#include "game/Collision/ColStore.h"
#include "game/Streaming.h"
#include "game/World.h"
#include "game/object.h"
#include "net/netgame.h"
#include <fstream>
#include <sstream>
#include <algorithm>

extern void RefreshVFSModFileCache();
extern bool SmartPrepareVFSBuffer(uint8_t* buffer, size_t size);
extern CGame* pGame;
extern CNetGame* pNetGame;

static std::string ExtractBaseNameWithoutExt(const std::string& filePath) {
    std::string path = filePath;
    std::replace(path.begin(), path.end(), '\\', '/');
    size_t pos = path.find_last_of('/');
    if (pos != std::string::npos) {
        path = path.substr(pos + 1);
    }
    size_t dotPos = path.find_last_of('.');
    if (dotPos != std::string::npos) {
        path = path.substr(0, dotPos);
    }
    std::transform(path.begin(), path.end(), path.begin(), ::tolower);
    return path;
}

bool CustomAssetManager::RegisterAsset(int modelId, AssetType type, const std::string& dffPath, const std::string& txdPath, const std::string& colPath) {
    try {
        CustomAsset asset;
        asset.modelId = modelId;
        asset.type = type;
        asset.dffPath = dffPath;
        asset.txdPath = txdPath;
        asset.colPath = colPath;
        asset.isLoaded = false;
        asset.isSpawned = false;

        if (modelId == 18888) {
            asset.worldPosition = CVector(1440.0f, -800.0f, 120.0f);
        }

        m_assets[modelId] = asset;
        FLog("CustomAssetManager: Registered model %d (Type: %d)", modelId, static_cast<int>(type));
        return true;
    } catch (...) {
        FLog("CustomAssetManager: Exception in RegisterAsset for model %d", modelId);
        return false;
    }
}

bool CustomAssetManager::LoadTXD(const std::string& txdName, const std::string& filePath, int& txdSlot) {
    try {
        txdSlot = CTxdStore::FindTxdSlot(txdName.c_str());
        if (txdSlot == -1) {
            txdSlot = CTxdStore::AddTxdSlot(txdName.c_str(), "txd", false);
        }
        if (txdSlot != -1) {
            CTxdStore::AddRef(txdSlot);
            int txdModelId = RESOURCE_ID_TXD + txdSlot;
            if (txdModelId < RESOURCE_ID_COL) {
                CStreaming::GetInfo(txdModelId).m_nLoadState = LOADSTATE_LOADED;
                CStreaming::GetInfo(txdModelId).SetFlags(STREAMING_KEEP_IN_MEMORY | STREAMING_GAME_REQUIRED);
            }
        }
        return txdSlot != -1;
    } catch (...) {
        FLog("CustomAssetManager: Exception in LoadTXD for %s", txdName.c_str());
        return false;
    }
}

bool CustomAssetManager::LoadCOL(const std::string& colName, const std::string& filePath, int& colSlot) {
    try {
        colSlot = CColStore::AddColSlot(colName.c_str());
        if (colSlot == -1) {
            FLog("CustomAssetManager: Failed to add COL slot for %s", colName.c_str());
            return false;
        }
        return true;
    } catch (...) {
        return false;
    }
}

bool CustomAssetManager::PrepareAssetOnMainThread(int modelId) {
    try {
        auto it = m_assets.find(modelId);
        if (it == m_assets.end()) return false;

        CustomAsset& asset = it->second;
        if (asset.isLoaded) return true;

        RefreshVFSModFileCache();

        std::string assetName = ExtractBaseNameWithoutExt(asset.dffPath);
        if (assetName.empty()) {
            assetName = "custom_" + std::to_string(modelId);
        }

        int txdSlot = -1;
        int colSlot = -1;

        if (!asset.txdPath.empty()) {
            std::string txdName = ExtractBaseNameWithoutExt(asset.txdPath);
            if (txdName.empty()) txdName = assetName;
            txdSlot = CTxdStore::FindTxdSlot(txdName.c_str());
            if (txdSlot == -1) {
                txdSlot = CTxdStore::AddTxdSlot(txdName.c_str(), "txd", false);
            }
            asset.txdSlot = txdSlot;
        }

        if (asset.type == AssetType::OBJECT && !asset.colPath.empty()) {
            std::string colName = ExtractBaseNameWithoutExt(asset.colPath);
            if (colName.empty()) colName = assetName;
            LoadCOL(colName, asset.colPath, colSlot);
            asset.colSlot = colSlot;
        }

        switch (asset.type) {
            case AssetType::VEHICLE:
                SetupVehicleModel(modelId, txdSlot, assetName);
                break;
            case AssetType::PED_SKIN:
                SetupPedModel(modelId, txdSlot, assetName);
                break;
            case AssetType::OBJECT:
                SetupObjectModel(modelId, txdSlot, colSlot, assetName);
                break;
            default:
                break;
        }

        if (modelId < TOTAL_DFF_MODEL_IDS) {
            if (CStreaming::GetInfo(modelId).m_nCdSize < 10) {
                CStreaming::GetInfo(modelId).m_nCdSize = 100;
            }
        }
        if (txdSlot != -1) {
            int txdModelId = RESOURCE_ID_TXD + txdSlot;
            if (txdModelId < RESOURCE_ID_COL) {
                if (CStreaming::GetInfo(txdModelId).m_nCdSize < 10) {
                    CStreaming::GetInfo(txdModelId).m_nCdSize = 100;
                }
                CStreaming::RequestModel(txdModelId, STREAMING_KEEP_IN_MEMORY | STREAMING_GAME_REQUIRED);
            }
        }

        CStreaming::RequestModel(modelId, STREAMING_KEEP_IN_MEMORY | STREAMING_GAME_REQUIRED);
        CStreaming::LoadAllRequestedModels(false);

        CBaseModelInfo* pModelInfo = CModelInfo::GetModelInfo(modelId);
        if (pModelInfo) {
            pModelInfo->m_nRefCount++;
        }

        asset.isLoaded = true;
        FLog("CustomAssetManager: Successfully prepared asset %d on Main Thread via Native CStreaming", modelId);
        return true;
    } catch (...) {
        FLog("CustomAssetManager: Exception caught in PrepareAssetOnMainThread for model %d. Skipping safely.", modelId);
        auto it = m_assets.find(modelId);
        if (it != m_assets.end()) {
            it->second.isLoaded = true;
        }
        return false;
    }
}

bool CustomAssetManager::LoadAsset(int modelId) {
    CGame::PostToMainThread([this, modelId]() {
        PrepareAssetOnMainThread(modelId);
    });
    return true;
}

void CustomAssetManager::SetupVehicleModel(int modelId, int txdSlot, const std::string& assetName) {
    try {
        CVehicleModelInfo* pModelInfo = CModelInfo::AddVehicleModel(modelId);
        if (pModelInfo) {
            memset(pModelInfo->m_modelName, 0, sizeof(pModelInfo->m_modelName));
            strncpy(pModelInfo->m_modelName, assetName.c_str(), sizeof(pModelInfo->m_modelName) - 1);
            pModelInfo->m_nKey = CKeyGen::GetUppercaseKey(assetName.c_str());
            pModelInfo->m_nTxdIndex = static_cast<int16_t>(txdSlot);
            pModelInfo->m_nVehicleType = VEHICLE_TYPE_AUTOMOBILE;
            pModelInfo->m_nHandlingId = 0;
            pModelInfo->m_nWheelModelIndex = 1;
            pModelInfo->m_fWheelSizeFront = 0.7f;
            pModelInfo->m_fWheelSizeRear = 0.7f;
        }
    } catch (...) {
        FLog("CustomAssetManager: Exception in SetupVehicleModel for %d", modelId);
    }
}

void CustomAssetManager::SetupPedModel(int modelId, int txdSlot, const std::string& assetName) {
    try {
        CPedModelInfo* pModelInfo = CModelInfo::AddPedModel(modelId);
        if (pModelInfo) {
            memset(pModelInfo->m_modelName, 0, sizeof(pModelInfo->m_modelName));
            strncpy(pModelInfo->m_modelName, assetName.c_str(), sizeof(pModelInfo->m_modelName) - 1);
            pModelInfo->m_nKey = CKeyGen::GetUppercaseKey(assetName.c_str());
            pModelInfo->m_nTxdIndex = static_cast<int16_t>(txdSlot);
            pModelInfo->m_nAnimType = 0;
            pModelInfo->m_nPedType = static_cast<ePedType>(0);
        }
    } catch (...) {
        FLog("CustomAssetManager: Exception in SetupPedModel for %d", modelId);
    }
}

void CustomAssetManager::SetupObjectModel(int modelId, int txdSlot, int colSlot, const std::string& assetName) {
    try {
        CAtomicModelInfo* pModelInfo = CModelInfo::AddAtomicModel(modelId);
        if (pModelInfo) {
            memset(pModelInfo->m_modelName, 0, sizeof(pModelInfo->m_modelName));

            const char* txdName = "milad";
            if (!assetName.empty()) {
                txdName = assetName.c_str();
            }

            if (txdSlot >= 0 && CTxdStore::ms_pTxdPool) {
                TxdDef* txd = CTxdStore::ms_pTxdPool->GetAt(txdSlot);
                if (txd && txd->name[0] != '\0') {
                    txdName = txd->name;
                }
            }

            strncpy(pModelInfo->m_modelName, txdName, sizeof(pModelInfo->m_modelName) - 1);
            pModelInfo->m_modelName[sizeof(pModelInfo->m_modelName) - 1] = '\0';

            pModelInfo->m_nKey = CKeyGen::GetUppercaseKey(pModelInfo->m_modelName);
            pModelInfo->m_nTxdIndex = static_cast<int16_t>(txdSlot);
            pModelInfo->m_fDrawDistance = 3000.0f;

            // Collision safety
            CBaseModelInfo* stockInfo = CModelInfo::GetModelInfo(18631);
            if (stockInfo && stockInfo->m_pColModel) {
                pModelInfo->m_pColModel = stockInfo->m_pColModel;
            } else {
                CStreaming::TryLoadModel(18631);
                stockInfo = CModelInfo::GetModelInfo(18631);
                if (stockInfo && stockInfo->m_pColModel) {
                    pModelInfo->m_pColModel = stockInfo->m_pColModel;
                }
            }
        }
    } catch (...) {
        FLog("CustomAssetManager: Exception in SetupObjectModel for %d", modelId);
    }
}

void CustomAssetManager::SpawnMiladTower(float x, float y, float z) {
    auto it = m_assets.find(18888);
    if (it != m_assets.end()) {
        it->second.worldPosition = CVector(x, y, z);
    }
}

void CustomAssetManager::ProcessPendingAssets() {
    try {
        if (!pNetGame || pNetGame->GetGameState() != GAMESTATE_CONNECTED) return;
        if (!pGame || !pGame->FindPlayerPed()) return;

        for (auto& pair : m_assets) {
            CustomAsset& asset = pair.second;
            if (!asset.isLoaded) {
                try {
                    PrepareAssetOnMainThread(asset.modelId);
                } catch (...) {
                    asset.isLoaded = true;
                }
            }

            if (asset.modelId == 18888 && asset.isLoaded && !asset.isSpawned) {
                try {
                    CBaseModelInfo* mi = CModelInfo::GetModelInfo(asset.modelId);
                    if (mi && mi->m_pColModel) {
                        CVector vecPos = asset.worldPosition;
                        CVector vecRot(0.0f, 0.0f, 0.0f);
                        CObject* pMilad = new CObject(asset.modelId, vecPos, vecRot, 3000.0f, 0);
                        if (pMilad) {
                            asset.isSpawned = true;
                            m_miladSpawned = true;
                            FLog("CustomAssetManager: Milad Tower spawned safely in world at (%.2f, %.2f, %.2f)", vecPos.x, vecPos.y, vecPos.z);
                        }
                    } else {
                        FLog("CustomAssetManager: Model or collision not valid for %d, skipping spawn", asset.modelId);
                        asset.isSpawned = true;
                    }
                } catch (...) {
                    FLog("CustomAssetManager: Exception spawning model %d, skipping gracefully", asset.modelId);
                    asset.isSpawned = true;
                }
            }
        }
    } catch (...) {
        FLog("CustomAssetManager: Exception caught in ProcessPendingAssets. Skipping frame.");
    }
}

bool CustomAssetManager::LoadCustomMap(const std::string& idePath, const std::string& iplPath) {
    try {
        std::ifstream ideFile(idePath);
        if (!ideFile.is_open()) {
            FLog("CustomAssetManager: Cannot open IDE file: %s", idePath.c_str());
            return false;
        }

        std::string line;
        bool inObjsSection = false;

        while (std::getline(ideFile, line)) {
            if (line == "objs") { inObjsSection = true; continue; }
            if (line == "end") { inObjsSection = false; continue; }

            if (inObjsSection && !line.empty() && line[0] != '#') {
                std::stringstream ss(line);
                int modelId;
                std::string modelName, txdName;
                ss >> modelId >> modelName >> txdName;

                CGame::PostToMainThread([modelId, modelName, txdName]() {
                    try {
                        CAtomicModelInfo* pInfo = CModelInfo::AddAtomicModel(modelId);
                        if (pInfo) {
                            memset(pInfo->m_modelName, 0, sizeof(pInfo->m_modelName));
                            strncpy(pInfo->m_modelName, modelName.c_str(), sizeof(pInfo->m_modelName) - 1);
                            pInfo->m_nKey = CKeyGen::GetUppercaseKey(modelName.c_str());
                            pInfo->m_nTxdIndex = static_cast<int16_t>(CTxdStore::FindTxdSlot(txdName.c_str()));

                            CBaseModelInfo* stockInfo = CModelInfo::GetModelInfo(18631);
                            if (!stockInfo || !stockInfo->m_pColModel) {
                                CStreaming::TryLoadModel(18631);
                                stockInfo = CModelInfo::GetModelInfo(18631);
                            }
                            if (stockInfo && stockInfo->m_pColModel) {
                                pInfo->m_pColModel = stockInfo->m_pColModel;
                            }
                        }
                    } catch (...) {}
                });
            }
        }
        ideFile.close();

        std::ifstream iplFile(iplPath);
        if (!iplFile.is_open()) {
            FLog("CustomAssetManager: Cannot open IPL file: %s", iplPath.c_str());
            return false;
        }

        bool inInstSection = false;
        while (std::getline(iplFile, line)) {
            if (line == "inst") { inInstSection = true; continue; }
            if (line == "end") { inInstSection = false; continue; }

            if (inInstSection && !line.empty() && line[0] != '#') {
                std::stringstream ss(line);
                int modelId;
                std::string name;
                int interior;
                float posX, posY, posZ, rotX, rotY, rotZ, rotW;
                char comma;

                ss >> modelId >> comma >> name >> comma >> interior >> comma
                   >> posX >> comma >> posY >> comma >> posZ >> comma
                   >> rotX >> comma >> rotY >> comma >> rotZ >> comma >> rotW;

                CGame::PostToMainThread([modelId, posX, posY, posZ, rotX, rotY, rotZ]() {
                    try {
                        CStreaming::TryLoadModel(modelId);
                        CVector vecPos(posX, posY, posZ);
                        CVector vecRot(rotX, rotY, rotZ);
                        CObject* pObject = new CObject(modelId, vecPos, vecRot, 3000.0f, 0);
                        if (pObject) {
                            FLog("CustomAssetManager: Spawned map object %d at (%.2f, %.2f, %.2f)", modelId, posX, posY, posZ);
                        }
                    } catch (...) {}
                });
            }
        }
        iplFile.close();
        return true;
    } catch (...) {
        FLog("CustomAssetManager: Exception in LoadCustomMap");
        return false;
    }
}
