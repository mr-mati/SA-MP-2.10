#include "PerformanceGovernor.h"
#include <sys/sysinfo.h>

void PerformanceGovernor::Initialize() {
    struct sysinfo info;
    if (sysinfo(&info) == 0) {
        uint64_t totalRamMB = (info.totalram * info.mem_unit) / (1024 * 1024);
        m_TotalRamMB = totalRamMB;
        uint64_t availRamMB = (info.freeram * info.mem_unit) / (1024 * 1024);

        if (totalRamMB < 3500) {
            m_Tier = DeviceTier::LOW;
            m_StreamingBufferSize = 180 * 1024 * 1024;
            m_MaxObjects = 180;
            m_MaxDrawDistance = 150.0f;
        } else if (totalRamMB < 6500) {
            m_Tier = DeviceTier::MID;
            m_StreamingBufferSize = 320 * 1024 * 1024;
            m_MaxObjects = 320;
            m_MaxDrawDistance = 220.0f;
        } else {
            m_Tier = DeviceTier::HIGH;
            m_StreamingBufferSize = 512 * 1024 * 1024;
            m_MaxObjects = 500;
            m_MaxDrawDistance = 300.0f;
        }
        FLog("PerformanceGovernor initialized: Tier=%s (RAM: %llu MB), StreamBuffer=%zu MB",
             m_Tier == DeviceTier::LOW ? "LOW" : (m_Tier == DeviceTier::MID ? "MID" : "HIGH"),
             (unsigned long long)totalRamMB, m_StreamingBufferSize / (1024 * 1024));
    }
}
