#include "../main.h"
#include "../game/game.h"
#include "netgame.h"

extern CGame *pGame;

// 0.3.7
CObjectPool::CObjectPool()
{
	for (OBJECTID ObjectID = 0; ObjectID < MAX_OBJECTS; ObjectID++)
	{
		m_bObjectSlotState[ObjectID] = false;
		m_pObjects[ObjectID] = nullptr;
	}

	m_iObjectCount = 0;
}
// 0.3.7
CObjectPool::~CObjectPool()
{
	for (OBJECTID ObjectID = 0; ObjectID < MAX_OBJECTS; ObjectID++)
	{
		Delete(ObjectID);
	}
}

bool CObjectPool::New(OBJECTID ObjectID, int iModel, CVector vecPos, CVector vecRot, float fDrawDistance)
{
	if (ObjectID >= MAX_OBJECTS) return false;

	if (m_bObjectSlotState[ObjectID] || m_pObjects[ObjectID] != nullptr) {
		Delete(ObjectID);
	}

	if (!pGame) return false;

	CObject* pNewObject = pGame->NewObject(iModel, vecPos, vecRot, fDrawDistance);
	if (!pNewObject || !pNewObject->m_pEntity) {
        FLog("CObjectPool::New: Failed to create object %d, model %d", ObjectID, iModel);
        delete pNewObject;
        m_pObjects[ObjectID] = nullptr;
        m_bObjectSlotState[ObjectID] = false;
        return false;
    }

	m_pObjects[ObjectID] = pNewObject;
	m_bObjectSlotState[ObjectID] = true;
	m_iObjectCount++;
	return true;
}

bool CObjectPool::Delete(OBJECTID ObjectID)
{
	if (ObjectID < MAX_OBJECTS && m_bObjectSlotState[ObjectID])
	{
		CObject* pObject = m_pObjects[ObjectID];
		m_pObjects[ObjectID] = nullptr;
		m_bObjectSlotState[ObjectID] = false;
		if (m_iObjectCount > 0) {
			m_iObjectCount--;
		}
		if (pObject)
		{
			delete pObject;
		}
	}

	return true;
}

#include "util/PerformanceGovernor.h"
#include <vector>
#include <algorithm>

void CObjectPool::Process()
{
	static uint32_t s_dwLastTick = 0;

	if (s_dwLastTick == 0) {
		s_dwLastTick = GetTickCount();
	}

	uint32_t dwThisTick = GetTickCount();
	float fElapsedTime = (dwThisTick - s_dwLastTick) / 1000.0f;

	// Frame tracking & Performance Governor update
	PerformanceGovernor::OnFrame();

	for (OBJECTID i = 0; i < MAX_OBJECTS; i++)
	{
		if (m_bObjectSlotState[i] && m_pObjects[i]) {
			m_pObjects[i]->Process(fElapsedTime);
		}
	}

	s_dwLastTick = dwThisTick;
}

CObject* CObjectPool::FindObjectFromGtaPtr(CPhysical* pGtaObject)
{
	if (!pGtaObject) return nullptr;

	for (OBJECTID ObjectID = 0; ObjectID < MAX_OBJECTS; ObjectID++)
	{
		if (m_bObjectSlotState[ObjectID] && m_pObjects[ObjectID] && m_pObjects[ObjectID]->m_pEntity && m_pObjects[ObjectID]->m_pEntity == pGtaObject)
			return m_pObjects[ObjectID];
	}

	return nullptr;
}

OBJECTID CObjectPool::FindIDFromGtaPtr(CPhysical* pGtaObject)
{
	if (!pGtaObject) return INVALID_OBJECT_ID;

	for (OBJECTID ObjectID = 0; ObjectID < MAX_OBJECTS; ObjectID++)
	{
		if (m_bObjectSlotState[ObjectID] && m_pObjects[ObjectID] && m_pObjects[ObjectID]->m_pEntity && m_pObjects[ObjectID]->m_pEntity == pGtaObject)
			return ObjectID;
	}

	return INVALID_OBJECT_ID;
}

void CObjectPool::ProcessMaterialText()
{
	for (OBJECTID ObjectID = 0; ObjectID < MAX_OBJECTS; ObjectID++)
	{
		if (m_bObjectSlotState[ObjectID] && m_pObjects[ObjectID])
		{
			m_pObjects[ObjectID]->ProcessMaterialText();
		}
	}
}
