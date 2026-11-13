//
// Created by roman on 11/19/2024.
//

#include <dlfcn.h>
#include <unordered_set>
#include <string>
#include "CUtil.h"
#include "game/Textures/TextureDatabaseRuntime.h"

static std::unordered_set<std::string> s_failedTextures;

uintptr_t CUtil::FindLib(const char* libname)
{
    void* handle = dlopen(libname, RTLD_LAZY);
    if (handle) {
        void* symbol = dlsym(handle, "JNI_OnLoad");
        if (symbol) {
            Dl_info info;
            if (dladdr(symbol, &info) != 0) {
                return reinterpret_cast<uintptr_t>(info.dli_fbase);
            }
        }
        dlclose(handle);
    }

    return 0;
}

RwTexture* CUtil::LoadTextureFromDB(const char* dbname, const char* texture)
{
    TextureDatabaseRuntime* db_handle = TextureDatabaseRuntime::GetDatabase(dbname);
    if(!db_handle)
    {
        std::string key = std::string(dbname ? dbname : "") + ":" + (texture ? texture : "");
        if (s_failedTextures.find(key) == s_failedTextures.end()) {
            s_failedTextures.insert(key);
            FLog("Error: Database not found! (%s)", dbname);
        }
        return nullptr;
    }

    TextureDatabaseRuntime::Register(db_handle);

    auto tex = CUtil::GetTexture(texture);
    if(!tex)
    {
        std::string key = std::string(dbname ? dbname : "") + ":" + (texture ? texture : "");
        if (s_failedTextures.find(key) == s_failedTextures.end()) {
            s_failedTextures.insert(key);
            FLog("Error: Texture (%s) not found in database (%s)", dbname, texture);
        }
        TextureDatabaseRuntime::Unregister(db_handle);
        return nullptr;
    }

    TextureDatabaseRuntime::Unregister(db_handle);

    return tex;
}

RwTexture* CUtil::GetTexture(const char* name)
{
    auto tex = TextureDatabaseRuntime::GetTexture(name);
    if (!tex)
    {
        if (name && s_failedTextures.find(name) == s_failedTextures.end()) {
            s_failedTextures.insert(name);
            FLog("WARNING! No tex = %s", name);
        }
        return nullptr;
    }
    ++tex->refCount;

    return tex;
}

void __fastcall CUtil::TransformPoint(RwV3d &result, const CSimpleTransform &t, const RwV3d &v)
{
    float cos_heading = cosf(t.m_fHeading);
    float sin_heading = sinf(t.m_fHeading);

    result = {
            t.m_vPosn.x + cos_heading * v.x - sin_heading * v.y,
            t.m_vPosn.y + sin_heading * v.x + cos_heading * v.y,
            v.z + t.m_vPosn.z
    };
}
