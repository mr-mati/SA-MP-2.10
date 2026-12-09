#pragma once

#include "main.h"

enum class DeviceTier {
    LOW,
    MID,
    HIGH
};

class PerformanceGovernor {
public:
    static PerformanceGovernor& GetInstance() {
        static PerformanceGovernor instance;
        return instance;
    }

    void Initialize();
    static void Init() { GetInstance().Initialize(); }
    static void OnFrame() {}
    static void EmergencyPurgeMemory() {}
    static void RecordModelLoadedThisFrame() {}
    DeviceTier GetTier() const { return m_Tier; }
    size_t GetStreamingBufferSize() const { return m_StreamingBufferSize; }
    int GetMaxObjects() const { return m_MaxObjects; }
    float GetMaxDrawDistance() const { return m_MaxDrawDistance; }
    uint64_t GetTotalRamMB() const { return m_TotalRamMB; }

private:
    PerformanceGovernor() = default;
    DeviceTier m_Tier = DeviceTier::MID;
    size_t m_StreamingBufferSize = 320 * 1024 * 1024;
    int m_MaxObjects = 320;
    float m_MaxDrawDistance = 220.0f;
    uint64_t m_TotalRamMB = 4096;
};
