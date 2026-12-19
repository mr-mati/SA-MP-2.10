#include "../main.h"
#include "../SafePointer.h"
#include "game.h"
#include "../net/netgame.h"
#include "util.h"

#include "RW/RenderWare.h"
#include "Streaming.h"
#include "game/Models/ModelInfo.h"
#include "TxdStore.h"
#include "World.h"

#include <cmath>

extern CGame* pGame;
extern CNetGame* pNetGame;
extern MaterialTextGenerator* pMaterialTextGenerator;

namespace {

constexpr float DegreesToRadians(float angleInDegrees)
{
    return angleInDegrees * PI / 180.0F;
}

bool CanSafelyAddToWorld(CPhysical* entity)
{
    return entity != nullptr && entity->m_pRwObject != nullptr && entity->m_matrix != nullptr;
}

bool IsValidCoord(const CVector& pos)
{
    return std::isfinite(pos.x) && std::isfinite(pos.y) && std::isfinite(pos.z);
}

}

static CBaseModelInfo* EnsureValidModelInfo(int modelId) {
    if (modelId < 0 || modelId >= CModelInfo::NUM_MODEL_INFOS) return nullptr;

    CBaseModelInfo* mi = CModelInfo::GetModelInfo(modelId);
    if (!mi || !IsValidReadPtr(mi, sizeof(CBaseModelInfo)) || !IsValidReadPtr((void*)mi->vtable, 8)) {
        mi = CModelInfo::AddAtomicModel(modelId);
    }

    if (mi) {
        int maxTxdSize = (CTxdStore::ms_pTxdPool) ? CTxdStore::ms_pTxdPool->GetSize() : 1000;
        if (mi->m_nTxdIndex < 0 || mi->m_nTxdIndex >= maxTxdSize) {
            int sampTxd = CTxdStore::FindTxdSlot("samp");
            if (sampTxd < 0) sampTxd = CTxdStore::FindTxdSlot("gta3");
            if (sampTxd < 0) sampTxd = 0;
            mi->m_nTxdIndex = static_cast<int16_t>(sampTxd);
        }
    }

    return mi;
}

CObject::CObject(int iModel, CVector vecPos, CVector vecRot, float fDrawDistance, uint8_t bAttached)
{
    m_AttachedVehicleID = INVALID_VEHICLE_ID;
    m_AttachedObjectID = INVALID_OBJECT_ID;
    m_vecAttachedPos = CVector(0.0f, 0.0f, 0.0f);
    m_vecAttachedRot = CVector(0.0f, 0.0f, 0.0f);
    m_bSyncRotation = true;

    m_MaterialTextIndex = 0;
    for (int i = 0; i < 16; i++)
    {
        m_MaterialTexture[i] = 0;
        m_MaterialTextTexture[i] = 0;
        m_dwMaterialColor[i] = 0;
        m_iMaterialType[i] = 0;
        m_szMaterialText[i] = nullptr;
        m_iMaterialSize[i] = 0;
        m_iMaterialFontSize[i] = 0;
        m_dwMaterialFontColor[i] = 0;
        m_dwMaterialBackColor[i] = 0;
        m_iMaterialTextAlign[i] = 0;
    }

    m_bHasMaterial = false;
    m_bHasMaterialText = false;
    m_bAttachedToPed = bAttached;
    m_bForceRender = false;
    m_fDrawDistance = fDrawDistance;

    m_pEntity = nullptr;
    m_byteMoving = 0;
    m_dwGTAId = 0;

    m_iModel = -1;
    m_fMoveSpeed = 0.0f;
    m_bNeedRotate = false;
    m_fDistanceToTargetPoint = 0.0f;
    m_dwMoveTick = 0;

    if (!IsValidCoord(vecPos)) {
        return;
    }

    if (iModel < 0 || iModel >= CModelInfo::NUM_MODEL_INFOS) {
        return;
    }

    EnsureValidModelInfo(iModel);

    if (!CStreaming::TryLoadModel(iModel)) {
        FLog("CObject: TryLoadModel returned false for model %d, attempting creation anyway", iModel);
    }

    m_iModel = iModel;

    ScriptCommand(&create_object, iModel, vecPos.x, vecPos.y, vecPos.z, &m_dwGTAId);
    if (!m_dwGTAId) {
        FLog("CObject: create_object failed for model %d, trying fallback model 18631", iModel);
        iModel = 18631;
        EnsureValidModelInfo(18631);
        CStreaming::TryLoadModel(18631);
        ScriptCommand(&create_object, 18631, vecPos.x, vecPos.y, vecPos.z, &m_dwGTAId);
    }

    if (!m_dwGTAId) {
        FLog("CObject: create_object failed for fallback 18631, trying fallback model 1226");
        iModel = 1226;
        EnsureValidModelInfo(1226);
        CStreaming::TryLoadModel(1226);
        ScriptCommand(&create_object, 1226, vecPos.x, vecPos.y, vecPos.z, &m_dwGTAId);
    }

    if (!m_dwGTAId) {
        FLog("CObject: Failed to create object entity for model %d", iModel);
        return;
    }

    ScriptCommand(&put_object_at, m_dwGTAId, vecPos.x, vecPos.y, vecPos.z);

    m_pEntity = GamePool_Object_GetAt(m_dwGTAId);
    if (!m_pEntity) {
        return;
    }

    InstantRotate(vecRot.x, vecRot.y, vecRot.z);

    if (m_pEntity) {
        if (!m_pEntity->m_pRwObject && CStreaming::IsModelLoaded(iModel)) {
            m_pEntity->SetModelIndex(iModel);
            InstantRotate(vecRot.x, vecRot.y, vecRot.z);
        }
        if (CanSafelyAddToWorld(m_pEntity) && !m_pEntity->IsAdded()) {
            CWorld::Add(m_pEntity);
        }
    }
}

CObject::~CObject()
{
    int modelToRemove = m_iModel;

    if (m_pEntity)
    {
        if (m_dwGTAId && GamePool_Object_GetAt(m_dwGTAId)) {
            ScriptCommand(&destroy_object, m_dwGTAId);
        }
        m_pEntity = nullptr;
        m_dwGTAId = 0;
    }

    if (modelToRemove >= 0 && modelToRemove < RESOURCE_ID_TOTAL)
    {
        CStreaming::RemoveModelIfNoRefs(modelToRemove);
    }

    for (int i = 0; i < 16; i++)
    {
        m_MaterialTexture[i] = 0;
        if (m_MaterialTextTexture[i]) {
            RwTextureDestroy(reinterpret_cast<RwTexture*>(m_MaterialTextTexture[i]));
            m_MaterialTextTexture[i] = 0;
        }
        if (m_szMaterialText[i] != nullptr) {
            delete[] m_szMaterialText[i];
            m_szMaterialText[i] = nullptr;
        }
    }
}

void CObject::Process(float fElapsedTime)
{
    if (!m_pEntity || !m_dwGTAId || GamePool_Object_GetAt(m_dwGTAId) != m_pEntity) {
        m_pEntity = nullptr;
        return;
    }

    if (!m_pEntity->m_pRwObject) {
        if (m_iModel >= 0 && m_iModel < CModelInfo::NUM_MODEL_INFOS) {
            CStreaming::TryLoadModel(m_iModel);
            if (CStreaming::IsModelLoaded(m_iModel)) {
                m_pEntity->SetModelIndex(m_iModel);
                if (m_pEntity->m_matrix) {
                    InstantRotate(m_vecRotation.x, m_vecRotation.y, m_vecRotation.z);
                }
            }
        }
    }

    if (CanSafelyAddToWorld(m_pEntity) && !m_pEntity->IsAdded()) {
        CWorld::Add(m_pEntity);
    }

    if (!m_pEntity->m_matrix) return;

    if (m_AttachedVehicleID != INVALID_VEHICLE_ID)
    {
        if (pNetGame)
        {
            CVehiclePool* pVehiclePool = pNetGame->GetVehiclePool();
            if (pVehiclePool)
            {
                CVehicle* pVehicle = pVehiclePool->GetAt(m_AttachedVehicleID);
                if (pVehicle && pVehicle->m_pVehicle && pVehicle->m_pVehicle->IsAdded())
                {
                    this->AttachToVehicle(pVehicle);
                }
            }
        }
        return;
    }

    if (m_AttachedObjectID != INVALID_OBJECT_ID)
    {
        if (pNetGame)
        {
            CObjectPool* pObjectPool = pNetGame->GetObjectPool();
            if (pObjectPool)
            {
                CObject* pObject = pObjectPool->GetAt(m_AttachedObjectID);
                if (pObject) {
                    this->AttachToObject(pObject);
                }
            }
        }
        return;
    }

    if (m_byteMoving & 1)
    {
        CVector vecSpeed(0.0f, 0.0f, 0.0f);
        RwMatrix matEnt = m_pEntity->GetMatrix().ToRwMatrix();
        float distance = fElapsedTime * m_fMoveSpeed;
        float remaining = DistanceRemaining(&matEnt);
        uint32_t dwThisTick = GetTickCount();

        float posX = matEnt.pos.x;
        float posY = matEnt.pos.y;
        float posZ = matEnt.pos.z;

        float f1 = ((float)(dwThisTick - m_dwMoveTick)) * 0.001f * m_fMoveSpeed;
        float f2 = m_fDistanceToTargetPoint - remaining;

        if (distance >= remaining)
        {
            m_pEntity->SetVelocity(vecSpeed);
            m_pEntity->SetTurnSpeed(vecSpeed);
            matEnt.pos.x = m_matTarget.pos.x;
            matEnt.pos.y = m_matTarget.pos.y;
            matEnt.pos.z = m_matTarget.pos.z;
            if (m_bNeedRotate) {
                m_quatTarget.GetMatrix(reinterpret_cast<RwMatrix*>(&matEnt));
            }

            if (m_pEntity->m_pRwObject) {
                m_pEntity->Remove();
                m_pEntity->SetMatrix((CMatrix&)matEnt);
                m_pEntity->UpdateRW();
                m_pEntity->UpdateRwFrame();
                if (CanSafelyAddToWorld(m_pEntity)) {
                    m_pEntity->Add();
                }
            } else {
                m_pEntity->SetMatrix((CMatrix&)matEnt);
            }
            StopMoving();
            return;
        }

        if (fElapsedTime <= 0.0f || remaining <= 0.0f) {
            return;
        }

        float delta = 1.0f / (remaining / distance);
        matEnt.pos.x += ((m_matTarget.pos.x - matEnt.pos.x) * delta);
        matEnt.pos.y += ((m_matTarget.pos.y - matEnt.pos.y) * delta);
        matEnt.pos.z += ((m_matTarget.pos.z - matEnt.pos.z) * delta);

        if (m_fDistanceToTargetPoint <= 0.0f) {
            return;
        }
        distance = remaining / m_fDistanceToTargetPoint;
        float slerpDelta = 1.0f - distance;

        delta = 1.0f / fElapsedTime;
        vecSpeed.x = (matEnt.pos.x - posX) * delta * 0.02f;
        vecSpeed.y = (matEnt.pos.y - posY) * delta * 0.02f;
        vecSpeed.z = (matEnt.pos.z - posZ) * delta * 0.02f;

        if (FloatOffset(f1, f2) > 0.1f)
        {
            if (f1 > f2)
            {
                delta = (f1 - f2) * 0.1f + 1.0f;
                vecSpeed.x *= delta;
                vecSpeed.y *= delta;
                vecSpeed.z *= delta;
            }

            if (f2 > f1)
            {
                delta = 1.0f - (f2 - f1) * 0.1f;
                vecSpeed.x *= delta;
                vecSpeed.y *= delta;
                vecSpeed.z *= delta;
            }
        }

        m_pEntity->SetVelocity(vecSpeed);
        m_pEntity->ApplyMoveSpeed();

        if (m_bNeedRotate)
        {
            float fx, fy, fz;
            GetRotation(&fx, &fy, &fz);
            distance = m_vecRotationTarget.z - distance * m_vecSubRotationTarget.z;
            vecSpeed.x = 0.0f;
            vecSpeed.y = 0.0f;
            vecSpeed.z = subAngle(remaining, distance) * 0.01f;
            if (vecSpeed.z <= 0.001f)
            {
                if (vecSpeed.z < -0.001f)
                    vecSpeed.z = -0.001f;
            }
            else
            {
                vecSpeed.z = 0.001f;
            }

            m_pEntity->SetTurnSpeed(vecSpeed);
            matEnt = m_pEntity->GetMatrix().ToRwMatrix();
            CQuaternion quat;
            quat.Slerp(&m_quatStart, &m_quatTarget, slerpDelta);
            quat.Normalize();
            quat.GetMatrix(reinterpret_cast<RwMatrix*>(&matEnt));
        }
        else
        {
            matEnt = m_pEntity->GetMatrix().ToRwMatrix();
        }

        if (m_pEntity->m_pRwObject) {
            m_pEntity->Remove();
            m_pEntity->SetMatrix((CMatrix&)matEnt);
            m_pEntity->UpdateRW();
            m_pEntity->UpdateRwFrame();
            if (CanSafelyAddToWorld(m_pEntity)) {
                m_pEntity->Add();
            }
        } else {
            m_pEntity->SetMatrix((CMatrix&)matEnt);
        }
    }
}

void CObject::SetRotation(CVector* vecRotation)
{
    if (!vecRotation) return;
    if (m_pEntity && GamePool_Object_GetAt(m_dwGTAId))
    {
        ScriptCommand(&set_object_rotation, m_dwGTAId, vecRotation->x, vecRotation->y, vecRotation->z);
        m_vecRotation.x = vecRotation->x;
        m_vecRotation.y = vecRotation->y;
        m_vecRotation.z = vecRotation->z;
    }
}

void CObject::InstantRotate(float x, float y, float z)
{
    if (!m_pEntity || !m_pEntity->m_matrix) return;
    if (!std::isfinite(x) || !std::isfinite(y) || !std::isfinite(z)) return;

    m_vecRotation.x = x;
    m_vecRotation.y = y;
    m_vecRotation.z = z;

    float rx = DegreesToRadians(x);
    float ry = DegreesToRadians(y);
    float rz = DegreesToRadians(z);

    CMatrix* mat = m_pEntity->m_matrix;
    CVector pos = mat->GetPosition();

    mat->SetRotate(rx, ry, rz);
    mat->GetPosition() = pos;

    if (m_pEntity->m_pRwObject) {
        m_pEntity->UpdateRW();
        m_pEntity->UpdateRwFrame();
    }
}

void CObject::GetRotation(float* pfX, float* pfY, float* pfZ)
{
    if (!m_pEntity || !m_pEntity->m_matrix) return;
    if (!pfX || !pfY || !pfZ) return;

    m_pEntity->m_matrix->ConvertToEulerAngles(pfX, pfY, pfZ, 21);

    *pfX = *pfX * 57.295776f * -1.0f;
    *pfY = *pfY * 57.295776f * -1.0f;
    *pfZ = *pfZ * 57.295776f * -1.0f;
}

void CObject::RotateMatrix(CVector vecRot)
{
    m_vecRotation = vecRot;

    vecRot.x *= 0.017453292f;
    vecRot.y *= 0.017453292f;
    vecRot.z *= 0.017453292f;

    float cosx = cos(vecRot.x);
    float sinx = sin(vecRot.x);

    float cosy = cos(vecRot.y);
    float siny = sin(vecRot.y);

    float cosz = cos(vecRot.z);
    float sinz = sin(vecRot.z);

    float sinzx = sinz * sinx;
    float coszx = cosz * sinx;

    m_matTarget.right.x = cosz * cosy - sinzx * siny;
    m_matTarget.right.y = coszx * siny + sinz * cosy;
    m_matTarget.right.z = -(siny * cosx);
    m_matTarget.up.x = -(sinz * cosx);
    m_matTarget.up.y = cosz * cosx;
    m_matTarget.up.z = sinx;
    m_matTarget.at.x = sinzx * cosy + cosz * siny;
    m_matTarget.at.y = sinz * siny - coszx * cosy;
    m_matTarget.at.z = cosy * cosx;
}

void CObject::ApplyMoveSpeed()
{
    if (m_pEntity && m_pEntity->m_matrix)
    {
        float fTimeStep = *(float*)(g_libGTASA + (VER_x32 ? 0x96B504 : 0xBDC58C));

        RwMatrix mat = m_pEntity->GetMatrix().ToRwMatrix();
        mat.pos.x += fTimeStep * m_pEntity->GetMoveSpeed().x;
        mat.pos.y += fTimeStep * m_pEntity->GetMoveSpeed().y;
        mat.pos.z += fTimeStep * m_pEntity->GetMoveSpeed().z;
        m_pEntity->SetMatrix((CMatrix&)mat);
    }
}

float CObject::DistanceRemaining(RwMatrix* matPos)
{
    if (!matPos) return 0.0f;
    float fSX = (matPos->pos.x - m_matTarget.pos.x) * (matPos->pos.x - m_matTarget.pos.x);
    float fSY = (matPos->pos.y - m_matTarget.pos.y) * (matPos->pos.y - m_matTarget.pos.y);
    float fSZ = (matPos->pos.z - m_matTarget.pos.z) * (matPos->pos.z - m_matTarget.pos.z);
    return (float)sqrt(fSX + fSY + fSZ);
}

void CObject::SetMaterial(int iModel, int iMaterialIndex, char* txdname, char* texturename, uint32_t dwColor)
{
    if (iMaterialIndex < 0 || iMaterialIndex >= 16) return;

    m_MaterialTexture[iMaterialIndex] = 0;

    const char* szTxd = txdname;
    const char* szTex = texturename;

    if (iModel > 0 && iModel < CModelInfo::NUM_MODEL_INFOS && iModel != 0xFFFF && iModel != 65535) {
        CBaseModelInfo* mi = CModelInfo::GetModelInfo(iModel);
        if (mi) {
            if ((!szTxd || !strcmp(szTxd, "none") || szTxd[0] == '\0') && mi->m_nTxdIndex >= 0 && CTxdStore::ms_pTxdPool) {
                TxdDef* txdDef = CTxdStore::ms_pTxdPool->GetAt(mi->m_nTxdIndex);
                if (txdDef && txdDef->name[0] != '\0') {
                    szTxd = txdDef->name;
                }
            }
            if ((!szTex || !strcmp(szTex, "none") || szTex[0] == '\0') && mi->m_modelName[0] != '\0') {
                szTex = mi->m_modelName;
            }
        }
    }

    if (szTxd && szTex && strcmp(szTxd, "none") != 0 && strcmp(szTex, "none") != 0 && szTxd[0] != '\0' && szTex[0] != '\0') {
        RwTexture* pTex = LoadTextureFromTxd(szTxd, szTex);
        if (pTex) {
            m_MaterialTexture[iMaterialIndex] = (uintptr_t)pTex;
        }
    }

    m_dwMaterialColor[iMaterialIndex] = dwColor;
    m_iMaterialType[iMaterialIndex] = MATERIAL_TYPE_MATERIAL;
    m_bHasMaterial = true;
}

void CObject::SetMaterialText(int index, char* text, int materialSize, char* fontname, int fontSize, bool bold,
    uint32_t dwFontColor, uint32_t dwBackColor, int textAlignment)
{
    if (index < 0 || index >= 16) return;
    if (!text) return;

    if (m_MaterialTextTexture[index]) {
        RwTextureDestroy(reinterpret_cast<RwTexture*>(m_MaterialTextTexture[index]));
        m_MaterialTextTexture[index] = 0;
    }

    m_MaterialTextIndex = index;

    m_dwMaterialColor[index] = 0;
    m_iMaterialType[index] = MATERIAL_TYPE_TEXT;

    if (m_szMaterialText[index] != nullptr) {
        delete[] m_szMaterialText[index];
        m_szMaterialText[index] = nullptr;
    }

    m_szMaterialText[index] = new char[2048];
    strncpy(m_szMaterialText[index], text, 2047);
    m_szMaterialText[index][2047] = '\0';

    m_iMaterialSize[index] = materialSize;
    m_iMaterialFontSize[index] = fontSize;
    m_dwMaterialFontColor[index] = dwFontColor;
    m_dwMaterialBackColor[index] = dwBackColor;
    m_iMaterialTextAlign[index] = textAlignment;
}

void CObject::ProcessMaterialText()
{
    if (!pMaterialTextGenerator) return;

    for (int i = 0; i < 16; i++)
    {
        if (m_iMaterialType[i] == MATERIAL_TYPE_TEXT && m_MaterialTextTexture[i] == 0 && m_szMaterialText[i] != nullptr)
        {
            m_iMaterialFontSize[i] *= 0.75f;
            m_MaterialTextTexture[i] = reinterpret_cast<uintptr_t>(pMaterialTextGenerator->Generate(
                m_szMaterialText[i], m_iMaterialSize[i], m_iMaterialFontSize[i],
                false, m_dwMaterialFontColor[i], m_dwMaterialBackColor[i],
                m_iMaterialTextAlign[i]));
            m_bHasMaterialText = true;
        }
    }
}

void CObject::MoveTo(float fX, float fY, float fZ, float fSpeed, float fRotX, float fRotY, float fRotZ)
{
    if (!m_pEntity || !m_pEntity->m_matrix) return;
    if (!std::isfinite(fX) || !std::isfinite(fY) || !std::isfinite(fZ)) return;

    RwMatrix mat = m_pEntity->GetMatrix().ToRwMatrix();

    if (m_byteMoving & 1) {
        this->StopMoving();
        mat.pos.x = m_matTarget.pos.x;
        mat.pos.y = m_matTarget.pos.y;
        mat.pos.z = m_matTarget.pos.z;

        if (m_bNeedRotate) {
            m_quatTarget.GetMatrix(reinterpret_cast<RwMatrix*>(&mat));
        }

        if (m_pEntity->m_pRwObject) {
            m_pEntity->Remove();
            m_pEntity->SetMatrix((CMatrix&)mat);
            m_pEntity->UpdateRW();
            m_pEntity->UpdateRwFrame();
            if (CanSafelyAddToWorld(m_pEntity)) {
                m_pEntity->Add();
            }
        } else {
            m_pEntity->SetMatrix((CMatrix&)mat);
        }
    }

    m_dwMoveTick = GetTickCount();
    m_fMoveSpeed = fSpeed;
    m_matTarget.pos.x = fX;
    m_matTarget.pos.y = fY;
    m_matTarget.pos.z = fZ;
    m_byteMoving |= 1;

    if (fRotX <= -999.0f || fRotY <= -999.0f || fRotZ <= -999.0f) {
        m_bNeedRotate = false;
    }
    else
    {
        m_bNeedRotate = true;

        CVector vecRot;
        RwMatrix matrix;
        this->GetRotation(&vecRot.x, &vecRot.y, &vecRot.z);
        m_vecRotationTarget.x = fixAngle(fRotX);
        m_vecRotationTarget.y = fixAngle(fRotY);
        m_vecRotationTarget.z = fixAngle(fRotZ);

        m_vecSubRotationTarget.x = subAngle(vecRot.x, fRotX);
        m_vecSubRotationTarget.y = subAngle(vecRot.y, fRotY);
        m_vecSubRotationTarget.z = subAngle(vecRot.z, fRotZ);

        this->RotateMatrix(CVector{ fRotX, fRotY, fRotZ });
        matrix = m_pEntity->GetMatrix().ToRwMatrix();
        m_quatStart.SetFromMatrix(&matrix);
        m_quatTarget.SetFromMatrix(&m_matTarget);
        m_quatStart.Normalize();
        m_quatTarget.Normalize();
    }

    m_fDistanceToTargetPoint = m_pEntity->GetDistanceFromPoint(m_matTarget.pos.x, m_matTarget.pos.y,
        m_matTarget.pos.z);
}

void CObject::StopMoving()
{
    if (m_pEntity) {
        CVector vec(0.0f, 0.0f, 0.0f);
        m_pEntity->SetVelocity(vec);
        m_pEntity->SetTurnSpeed(vec);
    }

    m_byteMoving &= ~1;
}

void CObject::SetAttachedObject(uint16_t ObjectID, CVector* vecPos, CVector* vecRot, bool bSyncRotation)
{
    if (ObjectID == INVALID_OBJECT_ID || !vecPos || !vecRot)
    {
        m_AttachedObjectID = INVALID_OBJECT_ID;
        m_vecAttachedPos = CVector(0.0f, 0.0f, 0.0f);
        m_vecAttachedRot = CVector(0.0f, 0.0f, 0.0f);
        m_bSyncRotation = false;
    }
    else
    {
        m_AttachedObjectID = ObjectID;
        m_vecAttachedPos = *vecPos;
        m_vecAttachedRot = *vecRot;
        m_bSyncRotation = bSyncRotation;
    }
}

void CObject::SetAttachedVehicle(uint16_t VehicleID, CVector* vecPos, CVector* vecRot)
{
    if (VehicleID == INVALID_VEHICLE_ID || !vecPos || !vecRot)
    {
        m_AttachedVehicleID = INVALID_VEHICLE_ID;
        m_vecAttachedPos = CVector(0.0f, 0.0f, 0.0f);
        m_vecAttachedRot = CVector(0.0f, 0.0f, 0.0f);
    }
    else
    {
        m_AttachedVehicleID = VehicleID;
        m_vecAttachedPos = *vecPos;
        m_vecAttachedRot = *vecRot;
    }
}

void CObject::AttachToVehicle(CVehicle* pVehicle)
{
    if (!pVehicle || !pVehicle->m_pVehicle || !pVehicle->m_pVehicle->m_matrix || !m_pEntity || !m_pEntity->m_matrix || !GamePool_Object_GetAt(m_dwGTAId)) return;

    m_AttachedVehicleID = pVehicle->m_dwGTAId;
    m_pEntity->m_bUsesCollision = false;
    m_pEntity->m_bCollisionProcessed = false;

    RwMatrix vehMat = pVehicle->m_pVehicle->GetMatrix().ToRwMatrix();

    CVector worldPos;
    worldPos.x = vehMat.pos.x + vehMat.right.x * m_vecAttachedPos.x + vehMat.up.x * m_vecAttachedPos.y + vehMat.at.x * m_vecAttachedPos.z;
    worldPos.y = vehMat.pos.y + vehMat.right.y * m_vecAttachedPos.x + vehMat.up.y * m_vecAttachedPos.y + vehMat.at.y * m_vecAttachedPos.z;
    worldPos.z = vehMat.pos.z + vehMat.right.z * m_vecAttachedPos.x + vehMat.up.z * m_vecAttachedPos.y + vehMat.at.z * m_vecAttachedPos.z;

    if (!IsValidCoord(worldPos)) return;

    RwMatrix objMat = vehMat;
    objMat.pos = { 0.0f, 0.0f, 0.0f };

    CVector axis{ 1.0f, 0.0f, 0.0f };
    if (std::isfinite(m_vecAttachedRot.x) && m_vecAttachedRot.x != 0.0f) {
        RwMatrixRotate(&objMat, &axis, m_vecAttachedRot.x, rwCOMBINEPOSTCONCAT);
    }
    axis.Set(0.0f, 1.0f, 0.0f);
    if (std::isfinite(m_vecAttachedRot.y) && m_vecAttachedRot.y != 0.0f) {
        RwMatrixRotate(&objMat, &axis, m_vecAttachedRot.y, rwCOMBINEPOSTCONCAT);
    }
    axis.Set(0.0f, 0.0f, 1.0f);
    if (std::isfinite(m_vecAttachedRot.z) && m_vecAttachedRot.z != 0.0f) {
        RwMatrixRotate(&objMat, &axis, m_vecAttachedRot.z, rwCOMBINEPOSTCONCAT);
    }

    objMat.pos = worldPos;

    if (m_pEntity->m_pRwObject) {
        if (m_pEntity->IsAdded()) {
            m_pEntity->Remove();
        }
        m_pEntity->SetMatrix((CMatrix&)objMat);
        m_pEntity->UpdateRW();
        m_pEntity->UpdateRwFrame();
        if (CanSafelyAddToWorld(m_pEntity)) {
            m_pEntity->Add();
        }
    } else {
        m_pEntity->SetMatrix((CMatrix&)objMat);
    }
}

void CObject::AttachToObject(CObject* pObject)
{
    if (!pObject || !pObject->m_pEntity || !pObject->m_pEntity->m_matrix || !m_pEntity || !m_pEntity->m_matrix || !GamePool_Object_GetAt(m_dwGTAId)) return;

    m_pEntity->m_bUsesCollision = false;
    m_pEntity->m_bCollisionProcessed = false;

    RwMatrix parentMat = pObject->m_pEntity->GetMatrix().ToRwMatrix();

    CVector worldPos;
    worldPos.x = parentMat.pos.x + parentMat.right.x * m_vecAttachedPos.x + parentMat.up.x * m_vecAttachedPos.y + parentMat.at.x * m_vecAttachedPos.z;
    worldPos.y = parentMat.pos.y + parentMat.right.y * m_vecAttachedPos.x + parentMat.up.y * m_vecAttachedPos.y + parentMat.at.y * m_vecAttachedPos.z;
    worldPos.z = parentMat.pos.z + parentMat.right.z * m_vecAttachedPos.x + parentMat.up.z * m_vecAttachedPos.y + parentMat.at.z * m_vecAttachedPos.z;

    if (!IsValidCoord(worldPos)) return;

    RwMatrix objMat = parentMat;
    objMat.pos = { 0.0f, 0.0f, 0.0f };

    CVector axis{ 1.0f, 0.0f, 0.0f };
    if (std::isfinite(m_vecAttachedRot.x) && m_vecAttachedRot.x != 0.0f) {
        RwMatrixRotate(&objMat, &axis, m_vecAttachedRot.x, rwCOMBINEPOSTCONCAT);
    }
    axis.Set(0.0f, 1.0f, 0.0f);
    if (std::isfinite(m_vecAttachedRot.y) && m_vecAttachedRot.y != 0.0f) {
        RwMatrixRotate(&objMat, &axis, m_vecAttachedRot.y, rwCOMBINEPOSTCONCAT);
    }
    axis.Set(0.0f, 0.0f, 1.0f);
    if (std::isfinite(m_vecAttachedRot.z) && m_vecAttachedRot.z != 0.0f) {
        RwMatrixRotate(&objMat, &axis, m_vecAttachedRot.z, rwCOMBINEPOSTCONCAT);
    }

    objMat.pos = worldPos;

    if (m_pEntity->m_pRwObject) {
        if (m_pEntity->IsAdded()) {
            m_pEntity->Remove();
        }
        m_pEntity->SetMatrix((CMatrix&)objMat);
        m_pEntity->UpdateRW();
        m_pEntity->UpdateRwFrame();
        if (CanSafelyAddToWorld(m_pEntity)) {
            m_pEntity->Add();
        }
    } else {
        m_pEntity->SetMatrix((CMatrix&)objMat);
    }
}

bool CObject::AttachedToMovingEntity()
{
    if (m_AttachedObjectID == INVALID_OBJECT_ID)
    {
        if (m_AttachedVehicleID != INVALID_VEHICLE_ID)
            return true;

        return (m_byteMoving & 1);
    }
    else
    {
        if (m_AttachedObjectID < MAX_OBJECTS)
        {
            if (pNetGame)
            {
                CObjectPool* pObjectPool = pNetGame->GetObjectPool();
                if (pObjectPool)
                {
                    CObject* pObject = pObjectPool->GetAt(m_AttachedObjectID);
                    if (pObject) return (pObject->m_byteMoving & 1);
                }
            }
        }
    }

    return false;
}

void CObject::SetPos(float x, float y, float z)
{
    if (!std::isfinite(x) || !std::isfinite(y) || !std::isfinite(z)) return;
    if (GamePool_Object_GetAt(m_dwGTAId))
    {
        ScriptCommand(&put_object_at, m_dwGTAId, x, y, z);
    }
}
