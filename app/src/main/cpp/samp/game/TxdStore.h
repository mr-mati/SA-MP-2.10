#pragma once

#include "common.h"
#include "TxdDef.h"
#include "Pool.h"

typedef CPool<TxdDef> CTxdPool;

class CTxdStore {
public:
    static inline CTxdPool* ms_pTxdPool = nullptr;

public:
    struct ScopedTXDSlot {
        bool m_bValid = false;

        explicit ScopedTXDSlot(int32 id) {
            if (id >= 0) {
                CTxdStore::PushCurrentTxd();
                CTxdStore::SetCurrentTxd(id);
                m_bValid = true;
            }
        }

        explicit ScopedTXDSlot(const char* txd) :
                ScopedTXDSlot{ CTxdStore::FindTxdSlot(txd) }
        {
        }

        ~ScopedTXDSlot() {
            if (m_bValid) {
                CTxdStore::PopCurrentTxd();
            }
        }
    };

public:
    static void InjectHooks();

    static void PushCurrentTxd();
    static void PopCurrentTxd();
    static void SetCurrentTxd(int32 index);

    static RwTexture* TxdStoreFindCB(const char* name);
    static RwTexture* TxdStoreLoadCB(const char* name, const char* mask);

    static bool PluginAttach();
    static void Initialise();
    static void Shutdown();
    static void GameShutdown();

    static int32 FindTxdSlot(const char* name);
    static int32 FindTxdSlot(uint32 hash);

    static int32 AddTxdSlot(const char* name, const char* dbName, bool keepCPU);
    static void RemoveTxdSlot(int32 index);
    static void RemoveTxd(int32 index);

    static bool LoadTxd(int32 index, const char* filename);
    static void AddRef(int32 index);

    static int32 GetNumRefs(int32 index);
    static uintptr_t GetTxd(int32 index);

    static int32 FindOrAddTxdSlot(const char* name, const char* dbName) {
        int32 slot = CTxdStore::FindTxdSlot(name);
        if (slot == -1) {
            slot = CTxdStore::AddTxdSlot(name, dbName, false);
        }
        return slot;
    }
};