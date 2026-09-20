#include "../main.h"
#include "game.h"
#include "util.h"
#include "RW/RenderWare.h"
#include "Streaming.h"
#include "Scene.h"
#include "VisibilityPlugins.h"
#include "game/Models/ModelInfo.h"
#include "game/Plugins/RpAnimBlendPlugin/RpAnimBlend.h"
#include "CRenderTarget.h"
#include <GLES2/gl2.h>

extern CGame* pGame;

CSnapShotHelper::CSnapShotHelper()
{
    m_camera = 0;
    m_light = 0;
    m_frame = 0;
    m_zBuffer = 0;
    m_raster = 0;

    SetUpScene();
}

void CSnapShotHelper::SetUpScene()
{
    m_light = RpLightCreate(2);
    if (m_light == 0) return;
    float rwColor[4] = { 1.0f, 1.0f, 1.0f, 1.0f };
    RpLightSetColor(m_light, reinterpret_cast<const RwRGBAReal *>(rwColor));

    m_zBuffer = RwRasterCreate(256, 256, 0, rwRASTERTYPEZBUFFER);
    m_camera = RwCameraCreate();
    m_frame = RwFrameCreate();
    CVector v = { 0.0f, 0.0f, 50.0f };
    RwFrameTranslate(m_frame, &v, rwCOMBINEPRECONCAT);
    CVector v1 = { 1.0f, 0.0f, 0.0f };
    RwFrameRotate(m_frame, &v1, 90.0f, rwCOMBINEPRECONCAT);

    if (!m_camera) return;
    if (!m_frame) return;

    m_camera->zBuffer = m_zBuffer;

    _rwObjectHasFrameSetFrame(m_camera, m_frame);
    RwCameraSetFarClipPlane(m_camera, 300.0f);
    RwCameraSetNearClipPlane(m_camera, 0.01f);
    RwV2d view = { 0.5f, 0.5f };
    RwCameraSetViewWindow(m_camera, &view);
    RwCameraSetProjection(m_camera, rwPERSPECTIVE);
    RpWorldAddCamera(Scene.m_pRpWorld, m_camera);
}

// 0.3.7
RwTexture* CSnapShotHelper::CreateObjectSnapShot(int iModel, uint32_t dwColor, CVector* vecRot, float fZoom)
{
    // Basic array bounds check ONLY. No hardcoded specific IDs.
    if (iModel < 0 || iModel > 20000 || !vecRot) return nullptr;

    FLog("Snapshot: START model=%d rot=(%.2f, %.2f, %.2f) zoom=%.2f",
         iModel, vecRot->x, vecRot->y, vecRot->z, fZoom);

    // Attempt to load the model
    if (!CStreaming::TryLoadModel(iModel)) {
        FLog("Snapshot: Model %d failed TryLoadModel. Aborting.", iModel);
        return nullptr;
    }

    // STRICT GUARD: Check if the DFF actually loaded successfully
    auto pModelInfo = CModelInfo::GetModelInfo(iModel);
    if (!pModelInfo) return nullptr;

    // FORCE the use of util's GetModelRWObject to read exact offset 0x34
    // DO NOT use pModelInfo->m_pRwObject under any circumstances!
    uintptr_t pBaseRwObj = GetModelRWObject(iModel);
    if (!pBaseRwObj || pBaseRwObj < 0x10000 || (pBaseRwObj & 3) != 0) {
        FLog("Snapshot: Model %d has NO base RwObject (rled error). Aborting to prevent SIGSEGV.", iModel);
        return nullptr;
    }

    // NEW PRE-CLONE GUARD: Prevent cloning corrupted objects which crash in RpClumpDestroy
    uint8_t baseType = *(uint8_t*)pBaseRwObj;
    if (baseType == 2) {
        RpClump* baseClump = (RpClump*)pBaseRwObj;
        RwLLLink *first = rwLinkListGetFirstLLLink(&baseClump->atomicList);
        if (!first || first == rwLinkListGetTerminator(&baseClump->atomicList)) {
            FLog("Snapshot: Model %d has EMPTY base Clump. Aborting.", iModel);
            return nullptr;
        }
        RpAtomic* baseAtomic = rwLLLinkGetData(first, RpAtomic, inClumpLink);
        if (!baseAtomic || (uintptr_t)baseAtomic < 0x10000 || !baseAtomic->geometry || (uintptr_t)baseAtomic->geometry < 0x10000) {
            FLog("Snapshot: Model %d has corrupted base Clump. Aborting.", iModel);
            return nullptr;
        }
    } else if (baseType == 1) {
        RpAtomic* baseAtomic = (RpAtomic*)pBaseRwObj;
        if (!baseAtomic->geometry || (uintptr_t)baseAtomic->geometry < 0x10000) {
            FLog("Snapshot: Model %d has corrupted base Atomic. Aborting.", iModel);
            return nullptr;
        }
    }

    auto pRwObject = ModelInfoCreateInstance(iModel);
    if (!pRwObject || (uintptr_t)pRwObject < 0x10000 || ((uintptr_t)pRwObject & 3) != 0) {
        return nullptr;
    }

    if ((uintptr_t)pRwObject == pBaseRwObj) {
        FLog("Snapshot: ModelInfoCreateInstance returned the base object! Leaking to prevent crash.");
        return nullptr;
    }

    uint8_t rwType = *(uint8_t*)pRwObject;
    if (rwType == 1) {
        RpAtomic* atomic = (RpAtomic*)pRwObject;
        if (!atomic->geometry || (uintptr_t)atomic->geometry < 0x10000 || ((uintptr_t)atomic->geometry & 3) != 0 || atomic->geometry->numVertices <= 0) {
            FLog("Snapshot: Corrupted atomic detected. Leaking to prevent crash.");
            return nullptr;
        }
    } else if (rwType == 2) {
        RpClump* clump = (RpClump*)pRwObject;
        if (!clump || (uintptr_t)clump < 0x10000 || ((uintptr_t)clump & 3) != 0) {
            FLog("Snapshot: Corrupted clump detected. Leaking to prevent crash.");
            return nullptr;
        }

        // Check first atomic
        RwLLLink *first = rwLinkListGetFirstLLLink(&clump->atomicList);
        if (first && first != rwLinkListGetTerminator(&clump->atomicList)) {
            RpAtomic* atomic = rwLLLinkGetData(first, RpAtomic, inClumpLink);
            if (!atomic || (uintptr_t)atomic < 0x10000 || ((uintptr_t)atomic & 3) != 0 || !atomic->geometry || (uintptr_t)atomic->geometry < 0x10000 || ((uintptr_t)atomic->geometry & 3) != 0 || atomic->geometry->numVertices <= 0) {
                FLog("Snapshot: Corrupted atomic inside clump. Leaking to prevent crash.");
                return nullptr;
            }
        }
    } else {
        FLog("Snapshot: Invalid rwType. Leaking to prevent crash.");
        return nullptr;
    }

    RwRaster* raster = RwRasterCreate(256, 256, 32, rwRASTERFORMAT8888 | rwRASTERTYPECAMERATEXTURE);
    if (!raster) {
        DestroyAtomicOrClump(reinterpret_cast<uintptr_t>(pRwObject));
        return nullptr;
    }

    RwTexture* bufferTexture = RwTextureCreate(raster);
    if (!bufferTexture) {
        RwRasterDestroy(raster);
        DestroyAtomicOrClump(reinterpret_cast<uintptr_t>(pRwObject));
        return nullptr;
    }

    float fRadius = GetModelColSphereRadius(iModel);
    if (fRadius <= 0.0f) fRadius = 1.0f;
    CVector vecCenter = { 0.0f, 0.0f, 0.0f };
    GetModelColSphereVecCenter(iModel, (RwV3d*)&vecCenter);

    RwFrame* parent = (RwFrame*)((RwObject*)pRwObject)->parent;
    bool bCreatedFrame = false;

    if (!parent) {
        if (rwType == 2) {
            // A valid RpClump ALWAYS has a frame assigned by ModelInfoCreateInstance.
            // If a clump lacks a frame, it is hopelessly corrupted (e.g., failed rled load).
            FLog("Snapshot: Clump %d has no frame. Corrupted. Aborting.", iModel);
            RwTextureDestroy(bufferTexture);
            DestroyAtomicOrClump(reinterpret_cast<uintptr_t>(pRwObject));
            return nullptr;
        }

        parent = RwFrameCreate();
        if (parent) {
            // rwType is 1 (Atomic). Atomics use RwObjectHasFrame, so this is safe.
            _rwObjectHasFrameSetFrame((void*)pRwObject, parent);
            bCreatedFrame = true;
        }
    }

    if (!parent) {
        RwTextureDestroy(bufferTexture);
        DestroyAtomicOrClump(reinterpret_cast<uintptr_t>(pRwObject));
        return nullptr;
    }

    float fCameraDist = (-0.1f - fRadius * 2.25f) * fZoom;
    RwV3d v = {
            -vecCenter.x,
            fCameraDist,
            50.0f - vecCenter.z
    };
    RwFrameTranslate(parent, &v, rwCOMBINEPRECONCAT);

    // --- Fix: Valid rotation axis ---
    if (iModel == 18631) {
        RwV3d vec = {0.0f, 0.0f, 1.0f}; // FIXED: Axis cannot be 0,0,0
        RwFrameRotate(parent, &vec, 180.0f, rwCOMBINEPRECONCAT);
    } else {
        if (vecRot->x != 0.0f) {
            RwV3d axis = {1.0f, 0.0f, 0.0f};
            RwFrameRotate(parent, &axis, vecRot->x, rwCOMBINEPRECONCAT);
        }
        if (vecRot->y != 0.0f) {
            RwV3d axis = {0.0f, 1.0f, 0.0f};
            RwFrameRotate(parent, &axis, vecRot->y, rwCOMBINEPRECONCAT);
        }
        if (vecRot->z != 0.0f) {
            RwV3d axis = {0.0f, 0.0f, 1.0f};
            RwFrameRotate(parent, &axis, vecRot->z, rwCOMBINEPRECONCAT);
        }
    }

    if (m_camera) {
        m_camera->frameBuffer = raster;

        // --- Fix: Cache & Restore Camera State ---
        CVisibilityPlugins::SetRenderWareCamera(m_camera);
        RwCameraClear(m_camera, reinterpret_cast<RwRGBA*>(&dwColor), 3);
        RwCameraBeginUpdate(m_camera);

        if (Scene.m_pRpWorld && m_light) RpWorldAddLight(Scene.m_pRpWorld, m_light);

        RwRenderStateSet(rwRENDERSTATEZTESTENABLE, (void*)true);
        RwRenderStateSet(rwRENDERSTATEZWRITEENABLE, (void*)true);
        RwRenderStateSet(rwRENDERSTATESHADEMODE, (void*)rwSHADEMODEGOURAUD);
        RwRenderStateSet(rwRENDERSTATEALPHATESTFUNCTIONREF, (void*)0);
        RwRenderStateSet(rwRENDERSTATECULLMODE, (void*)rwCULLMODENACULLMODE);
        RwRenderStateSet(rwRENDERSTATEFOGENABLE, (void*)false);

        DefinedState();
        FLog("Snapshot: Rendering object...");
        RenderClumpOrAtomic(reinterpret_cast<uintptr_t>(pRwObject));

        FLog("Snapshot: RwCameraEndUpdate...");
        RwCameraEndUpdate(m_camera);

        if (Scene.m_pRpWorld && m_light) {
            FLog("Snapshot: RpWorldRemoveLight...");
            RpWorldRemoveLight(Scene.m_pRpWorld, m_light);
        }

        // RESTORE THE MAIN SCENE CAMERA TO PREVENT CRASH
        if (Scene.m_pRwCamera) {
            FLog("Snapshot: Restoring main camera...");
            CVisibilityPlugins::SetRenderWareCamera(Scene.m_pRwCamera);
        }
    }

    if (bCreatedFrame && parent) {
        FLog("Snapshot: Destroying created frame...");
        _rwObjectHasFrameSetFrame((void*)pRwObject, nullptr);
        RwFrameDestroy(parent);
    }

    FLog("Snapshot: DestroyAtomicOrClump...");
    DestroyAtomicOrClump(reinterpret_cast<uintptr_t>(pRwObject));

    FLog("Snapshot: SUCCESS!");
    return bufferTexture;
}

RwTexture* CSnapShotHelper::CreatePedSnapShot(int iModel, uint32_t dwColor, CVector* vecRot, float fZoom)
{
    FLog("Ped snapshot: %d", iModel);

    CPlayerPed* pPed = new CPlayerPed(208, 0, 0.0f, 0.0f, 0.0f, 0.0f);
    if (!pPed) return nullptr;

    float posZ = iModel == 162 ? 50.15f : 50.05f;
    float posY = fZoom * -2.25f;

    pPed->m_pPed->SetPosn(0.0f, posY, posZ);
    pPed->SetModelIndex(iModel);
    pPed->m_pPed->SetCollisionChecking(false);

    RwMatrix mat = pPed->m_pPed->GetMatrix().ToRwMatrix();
    CVector axis { 1.0f, 0.0f, 0.0f };

    if (vecRot->x != 0.0f) RwMatrixRotate(&mat, &axis, vecRot->x);
    axis.Set(0.0f, 1.0f, 0.0f);
    if (vecRot->y != 0.0f) RwMatrixRotate(&mat, &axis, vecRot->y);
    axis.Set(0.0f, 0.0f, 1.0f);
    if (vecRot->z != 0.0f) RwMatrixRotate(&mat, &axis, vecRot->z);

    pPed->m_pPed->SetMatrix((CMatrix&)mat);

    CRenderTarget::Begin(256, 256, (RwRGBA*)&dwColor, false);

    RwRaster* raster = RwRasterCreate(256, 256, 32, rwRASTERFORMAT8888 | rwRASTERTYPECAMERATEXTURE);
    RwTexture* bufferTexture = RwTextureCreate(raster);

    if (!raster) {
        delete pPed;
        return nullptr;
    }

    if(!bufferTexture)
    {
        bufferTexture = RwTextureCreate(raster);
        FLog("ped take the texture");
    }

    m_camera->frameBuffer = raster;
    CVisibilityPlugins::SetRenderWareCamera(m_camera);
    RwCameraClear(m_camera, reinterpret_cast<RwRGBA *>(&dwColor), 3);
    RwCameraBeginUpdate((RwCamera*)m_camera);

    RpWorldAddLight(Scene.m_pRpWorld, m_light);
    RwRenderStateSet(rwRENDERSTATEZTESTENABLE, (void*)true);
    RwRenderStateSet(rwRENDERSTATEZWRITEENABLE, (void*)true);
    RwRenderStateSet(rwRENDERSTATESHADEMODE, (void*)rwSHADEMODEGOURAUD);
    RwRenderStateSet(rwRENDERSTATEFOGENABLE, (void*)false);
    DefinedState();

    pPed->m_pPed->Add();
    RpAnimBlendClumpUpdateAnimations(pPed->m_pPed->m_pRwClump, 100.0f, 1);
    RenderEntity(pPed->m_pPed);
    pPed->m_pPed->Remove();

    RwCameraEndUpdate((RwCamera*)m_camera);
    RpWorldRemoveLight(Scene.m_pRpWorld, m_light);

    // RESTORE THE MAIN SCENE CAMERA TO PREVENT CRASH
    if (Scene.m_pRwCamera) {
        CVisibilityPlugins::SetRenderWareCamera(Scene.m_pRwCamera);
    }

    delete pPed;
    CStreaming::RemoveModelIfNoRefs(iModel);

    return bufferTexture;
}

RwTexture* CSnapShotHelper::CreateVehicleSnapShot(int iModel, uint32_t dwColor, CVector* vecRot, float fZoom, uint32_t dwColor1, uint32_t dwColor2)
{
    if (iModel == 570) iModel = 538;
    else if (iModel == 569) iModel = 537;

    CVehicle* pVehicle = new CVehicle(iModel, 0.0f, 0.0f, 50.0f, 0.0f, false, false);
    if (!pVehicle || !pVehicle->m_pVehicle) {
        FLog("Failed to create vehicle");
        return nullptr;
    }

    pVehicle->m_pVehicle->SetCollisionChecking(false);

    float radius = GetModelColSphereRadius(iModel);
    if (radius <= 0.0f) radius = 1.0f;
    float posY = (-1.0f - (radius + radius)) * fZoom;

    if (pVehicle->GetVehicleSubtype() == VEHICLE_SUBTYPE_BOAT) {
        posY = -5.5f - radius * 2.5f;
    }

    pVehicle->m_pVehicle->SetPosn(0.0f, posY, 50.0f);

    if (dwColor1 != 0xFFFFFFFF && dwColor2 != 0xFFFFFFFF) {
        pVehicle->SetColor(dwColor1, dwColor2);
    }

    RwMatrix mat = pVehicle->m_pVehicle->GetMatrix().ToRwMatrix();
    CVector axis { 1.0f, 0.0f, 0.0f };

    if (vecRot->x != 0.0f) RwMatrixRotate(&mat, &axis, vecRot->x);
    axis.Set(0.0f, 1.0f, 0.0f);
    if (vecRot->y != 0.0f) RwMatrixRotate(&mat, &axis, vecRot->y);
    axis.Set(0.0f, 0.0f, 1.0f);
    if (vecRot->z != 0.0f) RwMatrixRotate(&mat, &axis, vecRot->z);

    pVehicle->m_pVehicle->SetMatrix((CMatrix&)mat);
    pVehicle->m_pVehicle->UpdateRW();

    CRenderTarget::Begin(256, 256, (RwRGBA*)&dwColor, false);
    RwRaster* raster = RwRasterCreate(256, 256, 32, rwRASTERFORMAT8888 | rwRASTERTYPECAMERATEXTURE);
    RwTexture* bufferTexture = RwTextureCreate(raster);

    if (!raster) {
        delete pVehicle;
        return nullptr;
    }

    if(!bufferTexture)
    {
        bufferTexture = RwTextureCreate(raster);
        FLog("veh take the texture");
    }

    m_camera->frameBuffer = raster;
    CVisibilityPlugins::SetRenderWareCamera(m_camera);
    RwCameraClear(m_camera, reinterpret_cast<RwRGBA *>(&dwColor), 3);
    RwCameraBeginUpdate((RwCamera*)m_camera);

    RpWorldAddLight(Scene.m_pRpWorld, m_light);
    RwRenderStateSet(rwRENDERSTATEZTESTENABLE, (void*)true);
    RwRenderStateSet(rwRENDERSTATEZWRITEENABLE, (void*)true);
    RwRenderStateSet(rwRENDERSTATESHADEMODE, (void*)rwSHADEMODEGOURAUD);
    RwRenderStateSet(rwRENDERSTATEFOGENABLE, (void*)false);
    DefinedState();

    pVehicle->m_pVehicle->Add();
    RenderEntity(pVehicle->m_pVehicle);
    pVehicle->m_pVehicle->Remove();

    RwCameraEndUpdate((RwCamera*)m_camera);
    RpWorldRemoveLight(Scene.m_pRpWorld, m_light);

    // RESTORE THE MAIN SCENE CAMERA TO PREVENT CRASH
    if (Scene.m_pRwCamera) {
        CVisibilityPlugins::SetRenderWareCamera(Scene.m_pRwCamera);
    }

    delete pVehicle;
    return bufferTexture;
}