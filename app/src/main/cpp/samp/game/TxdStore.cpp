#include "TxdStore.h"
#include "main.h"
#include "../vendor/armhook/patch.h"

extern uintptr_t LoadTexture(const char* texname);

static inline bool IsValidStrPtr(const char* ptr) {
    uintptr_t addr = reinterpret_cast<uintptr_t>(ptr);
#if defined(__LP64__) || defined(__aarch64__)
    if (addr < 0x100000000ULL || addr > 0x7FFFFFFFFFFFULL) return false;
#else
    if (addr < 0x10000U || addr > 0xFFFFFFFFU) return false;
#endif
    return ptr[0] != '\0';
}

static int32 (*orig_FindTxdSlot)(const char*) = nullptr;
static int32 (*orig_AddTxdSlot)(const char*, const char*, bool) = nullptr;
static void (*orig_SetCurrentTxd)(int32, const char*) = nullptr;

static int32 Hook_FindTxdSlot(const char* name) {
    if (!IsValidStrPtr(name)) return -1;
    if (orig_FindTxdSlot) {
        return orig_FindTxdSlot(name);
    }
    return -1;
}

static int32 Hook_AddTxdSlot(const char* name, const char* dbName, bool keepCPU) {
    if (!IsValidStrPtr(name)) return -1;
    if (!IsValidStrPtr(dbName)) dbName = "gta3";
    if (orig_AddTxdSlot) {
        return orig_AddTxdSlot(name, dbName, keepCPU);
    }
    return -1;
}

static void Hook_SetCurrentTxd(int32 index, const char* dbName) {
    if (index < 0) return;
    if (!IsValidStrPtr(dbName)) {
        dbName = nullptr;
    }
    if (orig_SetCurrentTxd) {
        orig_SetCurrentTxd(index, dbName);
    }
}

void CTxdStore::InjectHooks() {
    CHook::InlineHook("_ZN9CTxdStore11FindTxdSlotEPKc", &Hook_FindTxdSlot, &orig_FindTxdSlot);
    CHook::InlineHook("_ZN9CTxdStore10AddTxdSlotEPKcS1_b", &Hook_AddTxdSlot, &orig_AddTxdSlot);
    CHook::InlineHook("_ZN9CTxdStore13SetCurrentTxdEiPKc", &Hook_SetCurrentTxd, &orig_SetCurrentTxd);
}

int32 CTxdStore::GetNumRefs(int32 index) {
    if (index < 0) return 0;
    return CHook::CallFunction<int32>("_ZN9CTxdStore10GetNumRefsEi", index);
}

uintptr_t CTxdStore::GetTxd(int32 index) {
    if (index < 0) return 0;
    if (!ms_pTxdPool) {
        auto poolPtr = (CTxdPool**)CHook::getSym("_ZN9CTxdStore11ms_pTxdPoolE");
        if (poolPtr) ms_pTxdPool = *poolPtr;
    }
    if (ms_pTxdPool) {
        auto def = ms_pTxdPool->GetAt(index);
        return def ? reinterpret_cast<uintptr_t>(def->m_pRwDictionary) : 0;
    }
    return 0;
}

void CTxdStore::RemoveTxd(int32 index) {
    if (index < 0) return;
    CHook::CallFunction<void>("_ZN9CTxdStore9RemoveTxdEi", index);
}

void CTxdStore::RemoveTxdSlot(int32 index) {
    if (index < 0) return;
    CHook::CallFunction<void>("_ZN9CTxdStore13RemoveTxdSlotEi", index);
}

void CTxdStore::AddRef(int32 index) {
    if (index < 0) return;
    CHook::CallFunction<void>("_ZN9CTxdStore6AddRefEi", index);
}

int32 CTxdStore::FindTxdSlot(const char* name) {
    if (!IsValidStrPtr(name)) return -1;
    if (orig_FindTxdSlot) {
        return orig_FindTxdSlot(name);
    }
    return CHook::CallFunction<int32>("_ZN9CTxdStore11FindTxdSlotEPKc", name);
}

int32 CTxdStore::FindTxdSlot(uint32 hash) {
#ifdef __32BIT
    return CHook::CallFunction<int32>(g_libGTASA + 0x5D3F10 + 1, hash);
#else
    return -1;
#endif
}

int32 CTxdStore::AddTxdSlot(const char* name, const char* dbName, bool keepCPU) {
    if (!IsValidStrPtr(name)) return -1;
    if (!IsValidStrPtr(dbName)) dbName = "gta3";
    if (orig_AddTxdSlot) {
        return orig_AddTxdSlot(name, dbName, keepCPU);
    }
    return CHook::CallFunction<int32>("_ZN9CTxdStore10AddTxdSlotEPKcS1_b", name, dbName, keepCPU);
}

void CTxdStore::Initialise() {
    CHook::CallFunction<void>("_ZN9CTxdStore10InitialiseEv");
}

void CTxdStore::PushCurrentTxd() {
    CHook::CallFunction<void>("_ZN9CTxdStore14PushCurrentTxdEv");
}

RwTexture* CTxdStore::TxdStoreFindCB(const char* name) {
    if (!IsValidStrPtr(name)) return nullptr;
    return reinterpret_cast<RwTexture*>(LoadTexture(name));
}

void CTxdStore::PopCurrentTxd() {
    CHook::CallFunction<void>("_ZN9CTxdStore13PopCurrentTxdEv");
}

void CTxdStore::SetCurrentTxd(int32 index) {
    if (index < 0) return;
    if (orig_SetCurrentTxd) {
        orig_SetCurrentTxd(index, nullptr);
    } else {
        CHook::CallFunction<void>("_ZN9CTxdStore13SetCurrentTxdEiPKc", index, nullptr);
    }
}
