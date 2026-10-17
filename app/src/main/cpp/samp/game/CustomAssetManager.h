#pragma once

#include <string>
#include <unordered_map>
#include "game/Core/Vector.h"

enum class AssetType {
    VEHICLE = 0,
    PED_SKIN = 1,
    OBJECT = 2,
    MAP_IPL = 3
};

struct CustomAsset {
    int modelId;
    AssetType type;
    std::string dffPath;
    std::string txdPath;
    std::string colPath;
    int txdSlot = -1;
    int colSlot = -1;
    bool isLoaded = false;
    bool isSpawned = false;
    CVector worldPosition = CVector(0.0f, 0.0f, 0.0f);
};

class CustomAssetManager {
public:
    static CustomAssetManager& GetInstance() {
        static CustomAssetManager instance;
        return instance;
    }

    bool RegisterAsset(int modelId, AssetType type, const std::string& dffPath, const std::string& txdPath, const std::string& colPath = "");
    bool LoadAsset(int modelId);
    bool PrepareAssetOnMainThread(int modelId);
    void ProcessPendingAssets();
    bool LoadCustomMap(const std::string& idePath, const std::string& iplPath);

    void SpawnMiladTower(float x = 1440.0f, float y = -800.0f, float z = 120.0f);

    const std::unordered_map<int, CustomAsset>& GetLoadedAssets() const { return m_assets; }

private:
    std::unordered_map<int, CustomAsset> m_assets;
    bool m_miladSpawned = false;

    bool LoadTXD(const std::string& txdName, const std::string& filePath, int& txdSlot);
    bool LoadCOL(const std::string& colName, const std::string& filePath, int& colSlot);

    void SetupVehicleModel(int modelId, int txdSlot, const std::string& assetName);
    void SetupPedModel(int modelId, int txdSlot, const std::string& assetName);
    void SetupObjectModel(int modelId, int txdSlot, int colSlot, const std::string& assetName);
};
