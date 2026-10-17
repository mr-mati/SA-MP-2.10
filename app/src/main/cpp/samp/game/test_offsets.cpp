#include "Models/BaseModelInfo.h"
#include "../main.h"

void LogOffsets() {
    FLog("Offset m_pColModel = %zu", offsetof(CBaseModelInfo, m_pColModel));
}
