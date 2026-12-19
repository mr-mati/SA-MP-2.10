#pragma once

#define INVALID_OBJECT_ID	0xFFFF

class CObjectPool
{
public:
	CObjectPool();
	~CObjectPool();

	bool New(OBJECTID ObjectID, int iModel, CVector vecPos, CVector vecRot, float fDrawDistance);
	bool Delete(OBJECTID ObjectID);

	void Process();

	// 0.3.7
	CObject* GetAt(OBJECTID ObjectID) {
		if (ObjectID < MAX_OBJECTS && m_bObjectSlotState[ObjectID] && m_pObjects[ObjectID] && m_pObjects[ObjectID]->m_pEntity)
			return m_pObjects[ObjectID];
		
		return nullptr;
	}

    CObject *GetObjectFromGtaPtr(CEntityGTA *pGtaObject)
    {
        if (!pGtaObject) return nullptr;

        for (uint16_t x = 0; x < MAX_OBJECTS; x++)
        {
            if (m_bObjectSlotState[x] && m_pObjects[x] && m_pObjects[x]->m_pEntity && m_pObjects[x]->m_pEntity == pGtaObject)
                return m_pObjects[x];
        }

        return nullptr;
    }

	OBJECTID FindIDFromGtaPtr(CPhysical* pGtaObject);

	CObject* FindObjectFromGtaPtr(CPhysical* pGtaObject);

	void ProcessMaterialText();

	int GetCount() const { return m_iObjectCount; }

private:
	int			m_iObjectCount;
	bool		m_bObjectSlotState[MAX_OBJECTS];
	CObject*	m_pObjects[MAX_OBJECTS];
};
