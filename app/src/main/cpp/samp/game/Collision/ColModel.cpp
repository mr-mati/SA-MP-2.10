
#include "ColModel.h"
#include "main.h"
#include "game/MemoryMgr.h"
#include "../vendor/armhook/patch.h"
#include "Collision.h"

//#define COL_EXTRA_DEBUG

#ifdef COL_DEBUG
#define DEV_LOG_COL(...) DEV_LOG(__VA_ARGS__)
#else
#define DEV_LOG_COL(...)
#endif

CColModel::CColModel() : m_boundBox() {
    m_nColSlot = 0;
    m_pColData = nullptr;
    m_bHasCollisionVolumes = false;
    m_bIsSingleColDataAlloc = false;
    m_bIsActive = true;
}

CColModel::~CColModel() {
    if (!m_bIsActive) {
        return;
    }
    RemoveCollisionVolumes();
}

void CColModel::RemoveCollisionVolumes() {
    if (!m_pColData) {
        return;
    }

 //   Log("Removing: % [ColSlot: {}]", LOG_PTR(this), m_nColSlot);

    if (m_bIsSingleColDataAlloc) {
        CCollision::RemoveTrianglePlanes(m_pColData);
        CMemoryMgr::Free(m_pColData);
    } else {
        m_pColData->RemoveCollisionVolumes();
        delete m_pColData;
    }

    m_pColData = nullptr;
}

// 0x40F7C0
CColModel& CColModel::operator=(const CColModel& colModel) {
    assert(&colModel != this); // BUG(Prone) No self assignment check

    m_boundSphere = colModel.m_boundSphere;
    m_boundBox    = colModel.m_boundBox;

    if (m_pColData) {
        m_pColData->Copy(*colModel.m_pColData);
    } else {
        exit(0); // ???? What now? We don't copy the stuff ????
    }

    return *this;
}

void CColModel::MakeMultipleAlloc() {
    if (!m_bIsSingleColDataAlloc)
        return;

    const auto colData = new CCollisionData();
    assert(colData);

    colData->Copy(*m_pColData);
    delete m_pColData;

    m_bIsSingleColDataAlloc = false;
    m_pColData = colData;
}

void CColModel::AllocateData() {
    m_bIsSingleColDataAlloc = false;
    m_pColData = new CCollisionData();
    assert(m_pColData);
}

// Memory layout of m_pColData is: | CCollisionData | CColSphere[] | CColLine[]/CColDisk[] | CColBox[] | Vertices[] | CColTriangle[] |
void CColModel::AllocateData(int32 numSpheres, int32 numBoxes, int32 numLines, int32 numVertices, int32 numTriangles, bool bUsesDisks) {
    const auto baseSize = sizeof(CCollisionData);
    const auto spheresSize = numSpheres * sizeof(CColSphere);
    const auto linesOrDisksSize = bUsesDisks ? (numLines * sizeof(CColDisk)) : (numLines * sizeof(CColLine));
    const auto vertsSize = numVertices * sizeof(CompressedVector);
    const auto boxesSize = numBoxes * sizeof(CColBox);
    const auto trianglesSize = numTriangles * sizeof(CColTriangle);

    const auto spheresOffset = baseSize;
    const auto linesOrDisksOffset = spheresOffset + spheresSize;
    const auto boxesOffset = linesOrDisksOffset + linesOrDisksSize;
    const auto vertsOffset = boxesOffset + boxesSize;

    // ORIGINAL ALIGNMENT LOGIC, with possible bug
    // BUG?: Seems like it could clip the last 3 bytes of vertices array
    //  const auto trianglesOffset = (vertsOffset + vertsSize) & 0xFFFFFFFC; // Align the offset to 4 bytes boundary

    auto* pTrisStart = reinterpret_cast<void*>(vertsOffset + vertsSize);
    auto space = trianglesSize + 4;
    auto* pAlignedAddress = std::align(4, trianglesSize, pTrisStart, space); // 4 bytes aligned address
    const auto trianglesOffset = reinterpret_cast<uintptr>(pAlignedAddress);
    assert(trianglesOffset && trianglesOffset >= (vertsOffset + vertsSize)); // Just to make sure that the alignment works properly

    AllocateData(trianglesOffset + trianglesSize);
    m_pColData->m_nNumSpheres = numSpheres;
    m_pColData->m_nNumLines = numLines;
    m_pColData->m_nNumBoxes = numBoxes;
    m_pColData->m_nNumTriangles = numTriangles;

    m_pColData->m_pSpheres = m_pColData->GetPointerToColArray<CColSphere>(spheresOffset);
    if (bUsesDisks)
        m_pColData->m_pDisks = numLines ? m_pColData->GetPointerToColArray<CColDisk>(linesOrDisksOffset) : nullptr;
    else
        m_pColData->m_pLines = numLines ? m_pColData->GetPointerToColArray<CColLine>(linesOrDisksOffset) : nullptr;

    m_pColData->m_pBoxes = numBoxes ? m_pColData->GetPointerToColArray<CColBox>(boxesOffset) : nullptr;
    m_pColData->m_pVertices = numVertices ? m_pColData->GetPointerToColArray<CollisionVector>(vertsOffset) : nullptr;
    m_pColData->m_pTriangles = numTriangles ? m_pColData->GetPointerToColArray<CColTriangle>(trianglesOffset) : nullptr;
    m_pColData->m_pTrianglePlanes = nullptr;

    m_pColData->bUsesDisks = bUsesDisks;
}

void CColModel::AllocateData(int32 size) {
    DEV_LOG_COL("AllocateData[Size]: {} [ColSlot: {}; Size: {}]", LOG_PTR(this), m_nColSlot, size);

    m_bIsSingleColDataAlloc = true;
    m_pColData = static_cast<CCollisionData*>(CMemoryMgr::Malloc(size));
    assert(m_pColData);
}



void CColModel::CalculateTrianglePlanes() {
    if (m_pColData)
        m_pColData->CalculateTrianglePlanes();
}

void CColModel::RemoveTrianglePlanes() {
    if (m_pColData)
        m_pColData->RemoveTrianglePlanes();
}

void* CColModel::operator new(size_t size) {
    FLog("CColModel::operator new called (%zu)", size);
    return CMemoryMgr::Malloc(size);
}

static void (*CColModel_delete_orig)(void* data) = nullptr;

void CColModel_delete_hook(void* data) {
    if (!data) return;
    uintptr_t addr = reinterpret_cast<uintptr_t>(data);
    if (addr < 0x100000000ULL || addr > 0x7FFFFFFFFFULL || (addr & 7) != 0) {
        FLog("CColModel::delete: ignoring invalid pointer %p", data);
        return;
    }
    if (CColModel_delete_orig) {
        CColModel_delete_orig(data);
    }
}

void CColModel::operator delete(void* data) {
    CColModel_delete_hook(data);
}

static void (*CBaseModelInfo_DeleteCollisionModel_orig)(void* thiz) = nullptr;

void CBaseModelInfo_DeleteCollisionModel_hook(void* thiz) {
    if (!thiz) return;
    uintptr_t addr = reinterpret_cast<uintptr_t>(thiz);
#if defined(__LP64__) || defined(__aarch64__)
    if (addr < 0x100000000ULL || addr > 0x7FFFFFFFFFFFULL) return;
    uintptr_t* pColModelPtr = reinterpret_cast<uintptr_t*>(addr + 0x30);
#else
    if (addr < 0x10000U || addr > 0xFFFFFFFFU) return;
    uintptr_t* pColModelPtr = reinterpret_cast<uintptr_t*>(addr + 0x14);
#endif

    if (pColModelPtr && *pColModelPtr) {
        uintptr_t colAddr = *pColModelPtr;
#if defined(__LP64__) || defined(__aarch64__)
        if (colAddr < 0x100000000ULL || colAddr > 0x7FFFFFFFFFFFULL || (colAddr & 7) != 0) {
#else
        if (colAddr < 0x10000U || colAddr > 0xFFFFFFFFU || (colAddr & 3) != 0) {
#endif
            *pColModelPtr = 0;
            return;
        }
    }

    if (CBaseModelInfo_DeleteCollisionModel_orig) {
        CBaseModelInfo_DeleteCollisionModel_orig(thiz);
    }
}

// ============= hooks
void CColModel::InjectHooks() {
    CHook::InlineHook("_ZN9CColModeldlEPv", &CColModel_delete_hook, &CColModel_delete_orig);
    CHook::InlineHook("_ZN14CBaseModelInfo20DeleteCollisionModelEv", &CBaseModelInfo_DeleteCollisionModel_hook, &CBaseModelInfo_DeleteCollisionModel_orig);
}
