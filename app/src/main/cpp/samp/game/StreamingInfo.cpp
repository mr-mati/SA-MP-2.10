#include "StreamingInfo.h"
#include "Streaming.h"
#include "../vendor/armhook/patch.h"

void CStreamingInfo::InjectHooks() {
    ms_pArrayBase = CStreaming::ms_aInfoForModel;
    CHook::Write(g_libGTASA + (VER_x32 ? 0x00678578 : 0x84EB18), &CStreamingInfo::ms_pArrayBase);
}

// 0x407460
void CStreamingInfo::Init() {
    m_nLoadState = LOADSTATE_NOT_LOADED;
    m_nNextIndex = -1;
    m_nPrevIndex = -1;
    m_nNextIndexOnCd = -1;
    m_nImgId = 0;
    m_nCdSize = 0;
    m_nCdPosn = 0;
}

// 0x407570
size_t CStreamingInfo::GetCdPosn() const {
    if (m_nImgId >= TOTAL_IMG_ARCHIVES) return m_nCdPosn;
    return m_nCdPosn + CStreaming::ms_files[m_nImgId].m_StreamHandle;
}

// 0x4075E0
void CStreamingInfo::SetCdPosnAndSize(size_t CdPosn, size_t CdSize) {
    m_nCdPosn = CdPosn;
    m_nCdSize = CdSize;
}

// 0x4075A0
bool CStreamingInfo::GetCdPosnAndSize(size_t& CdPosn, size_t& CdSize) {
    if (!HasCdPosnAndSize())
        return false;
    CdPosn = GetCdPosn();
    CdSize = m_nCdSize;
    return true;
}

// 0x407560
bool CStreamingInfo::InList() const {
    return m_nNextIndex >= 0 && m_nNextIndex < RESOURCE_ID_TOTAL &&
           m_nPrevIndex >= 0 && m_nPrevIndex < RESOURCE_ID_TOTAL;
}

// 0x407480
void CStreamingInfo::AddToList(CStreamingInfo* after) {
    if (!after || !ms_pArrayBase) return;
    if (InList()) return; // May not be in a list (As that would corrupt the list)

    int16 thisIndex = static_cast<int16>(this - ms_pArrayBase);
    int16 afterIndex = static_cast<int16>(after - ms_pArrayBase);
    if (thisIndex < 0 || thisIndex >= RESOURCE_ID_TOTAL) return;
    if (afterIndex < 0 || afterIndex >= RESOURCE_ID_TOTAL) return;

    int16 oldNextIndex = after->m_nNextIndex;
    if (oldNextIndex < 0 || oldNextIndex >= RESOURCE_ID_TOTAL) return;

    m_nNextIndex = oldNextIndex;
    m_nPrevIndex = afterIndex;

    after->m_nNextIndex = thisIndex;
    ms_pArrayBase[oldNextIndex].m_nPrevIndex = thisIndex;
}

// 0x4074E0
void CStreamingInfo::RemoveFromList() {
    if (!ms_pArrayBase || !InList()) return;

    int16 nextIdx = m_nNextIndex;
    int16 prevIdx = m_nPrevIndex;

    if (nextIdx >= 0 && nextIdx < RESOURCE_ID_TOTAL) {
        ms_pArrayBase[nextIdx].m_nPrevIndex = prevIdx;
    }
    if (prevIdx >= 0 && prevIdx < RESOURCE_ID_TOTAL) {
        ms_pArrayBase[prevIdx].m_nNextIndex = nextIdx;
    }

    m_nNextIndex = -1;
    m_nPrevIndex = -1;
}
