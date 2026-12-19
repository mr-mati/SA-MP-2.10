#include "../main.h"
#include "game.h"
#include "../net/netgame.h"
#include "vehicle.h"
#include "Streaming.h"
#include "World.h"
#include "game/Collision/ColStore.h"
#include "game/IplStore.h"

extern CGame* pGame;
extern CNetGame* pNetGame;

bool bInProcessDetachTrailer = false;

CVehicle::CVehicle(int iType, float fX, float fY, float fZ, float fRotation, bool bPreloaded, bool bSiren)
{
	RwMatrix matEnt;
	static CVehicleGTA* pCreatedTrain = nullptr;

	m_pVehicle = nullptr;
	m_dwGTAId = 0;
	m_pTrailer = nullptr;

	if ((iType != TRAIN_PASSENGER_LOCO) &&
		(iType != TRAIN_FREIGHT_LOCO) &&
		(iType != TRAIN_PASSENGER) &&
		(iType != TRAIN_FREIGHT) &&
		(iType != TRAIN_TRAM)) {

        CVector vecPos(fX, fY, fZ);
        CColStore::AddCollisionNeededAtPosn(&vecPos);
        CColStore::LoadCollision(&vecPos, false);
        CColStore::EnsureCollisionIsInMemory(&vecPos);
        CIplStore::LoadIpls(&vecPos, false);
        CIplStore::EnsureIplsAreInMemory(&vecPos);

        if (!CStreaming::TryLoadModel(iType)) {
            FLog("CVehicle: Failed to load model %d, falling back to 400", iType);
            iType = 400; // Landstalker fallback
            if (!CStreaming::TryLoadModel(iType)) {
                m_pVehicle = nullptr;
                m_dwGTAId = 0;
                return;
            }
        }

		ScriptCommand(&create_car, iType, fX, fY, fZ, &m_dwGTAId);
		if (!m_dwGTAId) {
			m_pVehicle = nullptr;
			return;
		}

		ScriptCommand(&set_car_z_angle, m_dwGTAId, fRotation);
		ScriptCommand(&car_gas_tank_explosion, m_dwGTAId, 0);
		ScriptCommand(&set_car_hydraulics, m_dwGTAId, 0);
		ScriptCommand(&toggle_car_tires_vulnerable, m_dwGTAId, 0);

		m_pVehicle = GamePool_Vehicle_GetAt(m_dwGTAId);

		if (m_pVehicle) 
		{
			m_pVehicle->m_nDoorLock = (eCarLock)0;
			m_bIsLocked = false;

			bool bWasAdded = m_pVehicle->IsAdded();
			if (bWasAdded) {
				CWorld::Remove(m_pVehicle);
			}

			m_pVehicle->GetMatrix(&matEnt);
			matEnt.pos.x = fX;
			matEnt.pos.y = fY;
			matEnt.pos.z = fZ;

			if (GetVehicleSubtype() != VEHICLE_SUBTYPE_BIKE &&
				GetVehicleSubtype() != VEHICLE_SUBTYPE_PUSHBIKE)
				matEnt.pos.z += 0.25f;

			m_pVehicle->SetMatrix((CMatrix&)matEnt);
			m_pVehicle->UpdateRwFrame();
			m_bPreloaded = bPreloaded;

			if (bWasAdded) {
				CWorld::Add(m_pVehicle);
			} else {
				if (!m_pVehicle->IsAdded()) {
					CWorld::Add(m_pVehicle);
				}
			}
		}

        FLog("VEH_DIAG | model=%d | gtaId=%u | ptr=%p | rw=%p | added=%d | pos=(%.1f,%.1f,%.1f)",
            iType,
            m_dwGTAId,
            m_pVehicle,
            m_pVehicle ? m_pVehicle->m_pRwObject : nullptr,
            (m_pVehicle && m_pVehicle->IsAdded()) ? 1 : 0,
            fX,
            fY,
            fZ);
	}
	else if ((iType == TRAIN_PASSENGER_LOCO) ||
		(iType == TRAIN_FREIGHT_LOCO) ||
		(iType == TRAIN_TRAM))
	{
		if (iType == TRAIN_PASSENGER_LOCO) iType = 5;
		else if (iType == TRAIN_FREIGHT_LOCO) iType = 3;
		else if (iType == TRAIN_TRAM) iType = 9;

		uint32_t dwDirection = 0;
		if (fRotation > 180.0f) {
			dwDirection = 1;
		}

        if (!CStreaming::TryLoadModel(TRAIN_PASSENGER_LOCO)) {
            FLog("CVehicle: Train model failed to load");
            m_pVehicle = nullptr;
            m_dwGTAId = 0;
            return;
        }

        if (!CStreaming::TryLoadModel(TRAIN_PASSENGER)) {
            FLog("CVehicle: Train passenger model failed to load");
            m_pVehicle = nullptr;
            m_dwGTAId = 0;
            return;
        }

        if (!CStreaming::TryLoadModel(TRAIN_FREIGHT_LOCO)) {
            FLog("CVehicle: Train freight loco model failed to load");
            m_pVehicle = nullptr;
            m_dwGTAId = 0;
            return;
        }

        if (!CStreaming::TryLoadModel(TRAIN_FREIGHT)) {
            FLog("CVehicle: Train freight model failed to load");
            m_pVehicle = nullptr;
            m_dwGTAId = 0;
            return;
        }
        if (!CStreaming::TryLoadModel(TRAIN_TRAM)) {
            FLog("CVehicle: Train tram model failed to load");
            m_pVehicle = nullptr;
            m_dwGTAId = 0;
            return;
        }

		ScriptCommand(&create_train, iType, fX, fY, fZ, dwDirection, &m_dwGTAId);
		m_pVehicle = GamePool_Vehicle_GetAt(m_dwGTAId);

		pCreatedTrain = m_pVehicle;
	}
	else
	{
		m_pVehicle = pCreatedTrain;
	}
}

CVehicle::~CVehicle()
{
	m_pVehicle = GamePool_Vehicle_GetAt(m_dwGTAId);

	if (m_pVehicle)
	{

		if (m_pTrailer) {
			DetachTrailer();
			m_pTrailer = nullptr;
		}

		ScriptCommand(&destroy_car, m_dwGTAId);
	}
}

void CVehicle::LinkToInterior(int iInterior)
{
	if (m_pVehicle) {
		ScriptCommand(&link_vehicle_to_interior, m_dwGTAId, iInterior);
	}
}

void CVehicle::SetColor(uint8_t iColor1, uint8_t iColor2)
{
	if (m_pVehicle)
	{
		m_pVehicle->m_nPrimaryColor = iColor1;
		m_pVehicle->m_nSecondaryColor = iColor2;
		m_byteColor1 = iColor1;
		m_byteColor2 = iColor2;
		m_bHaveColor = true;
	}
}

void CVehicle::SetHealth(float fHealth)
{
	if (m_pVehicle)
	{
		m_pVehicle->fHealth = fHealth;
	}
}

float CVehicle::GetHealth()
{
	if (m_pVehicle)
	{
		return m_pVehicle->fHealth;
	}

	return 0.0f;
}

void CVehicle::SetDoorState(int iState)
{

}

int CVehicle::GetVehicleSubtype()
{
	if (m_pVehicle)
	{
		if (m_pVehicle->m_nType == ENTITY_TYPE_VEHICLE)
		{
			return m_pVehicle->m_nVehicleSubType;
		}
	}

	return 0;
}

void CVehicle::SetWheelPoppedStatus(uint8_t bytePoppedStatus)
{

}

void CVehicle::UpdateDamageStatus(uint32_t dwPanelDamage, uint32_t dwDoorDamage, uint8_t byteLightDamage)
{

}

void CVehicle::ApplyEngineState(int iState)
{
	if (m_pVehicle)
	{
		if (iState)
		{
			m_pVehicle->m_nVehicleFlags.bEngineOn = 1;
		}
		else
		{
			m_pVehicle->m_nVehicleFlags.bEngineOn = 0;
		}
	}
}

void CVehicle::ApplyLightState(int iState)
{
	if (m_pVehicle)
	{
		if (iState)
		{
			m_pVehicle->m_nVehicleFlags.bLightsOn = 1;
		}
		else
		{
			m_pVehicle->m_nVehicleFlags.bLightsOn = 0;
		}
	}
}

bool CVehicle::IsDriverLocalPlayer()
{
	if (m_pVehicle)
	{
		if (m_pVehicle->pDriver == pGame->FindPlayerPed()->m_pPed)
		{
			return true;
		}
	}

	return false;
}

bool CVehicle::IsOccupied()
{
	if (m_pVehicle)
	{
		if (m_pVehicle->pDriver) return true;
		if (m_pVehicle->m_nNumPassengers) return true;
	}

	return false;
}

bool CVehicle::HasSunk()
{
	if (m_pVehicle)
	{
		return m_pVehicle->m_nVehicleFlags.bIsDrowning;
	}

	return false;
}

bool CVehicle::UpdateLastDrivenTime()
{
	if (IsOccupied())
	{
		m_dwTimeSinceLastDriven = GetTickCount();
		return true;
	}
	return false;
}

void CVehicle::UpdateColor()
{
	if (m_bHaveColor)
	{
		SetColor(m_byteColor1, m_byteColor2);
	}
}

void CVehicle::ProcessMarkers()
{

}

void CVehicle::DetachTrailer()
{

}

bool CVehicle::VerifyInstance() { return m_pVehicle != nullptr; }
bool CVehicle::IsATrainPart() { return false; }
bool CVehicle::IsATrailer() { return false; }
CVehicle* CVehicle::GetTrailer() { return m_pTrailer; }
CVehicle* CVehicle::GetTractor() { return nullptr; }
void CVehicle::SetTrailer(CVehicle* pTrailer) { m_pTrailer = pTrailer; }
float CVehicle::GetTrainSpeed() { return 0.0f; }
bool CVehicle::SirenEnabled() { return m_bSiren; }
void CVehicle::EnableSiren(bool bState) { m_bSiren = bState; }
bool CVehicle::IsLandingGearNotUp() { return false; }
float CVehicle::GetBikeLean() { return 0.0f; }
uint16_t CVehicle::GetHydraThrusters() { return 0; }
bool CVehicle::IsATowTruck() { return false; }
void CVehicle::AttachTrailer() {}
bool CVehicle::HasADriver() { return m_pVehicle && m_pVehicle->pDriver != nullptr; }
void CVehicle::SetComponentOpenState(int a, int b, float c) {}
void CVehicle::CloseWindow(unsigned char c) {}
void CVehicle::OpenWindow(unsigned char c) {}
bool CVehicle::IsRCVehicle() { return false; }
void CVehicle::RemoveComponent(int id) {}
void CVehicle::AddComponent(int id) {}
void CVehicle::SetPaintJob(uint8_t id) {}
void CVehicle::SetDamageStatus(uint32_t a, uint32_t b, uint8_t c) {}
void CVehicle::SetTireDamageStatus(uint8_t a) {}
void CVehicle::SetZAngle(float f) {}
void CVehicle::SetInvulnerable(bool b) {}
void CVehicle::RemoveEveryoneFromVehicle() {}
void CVehicle::SetPanelDamageStatus(uint32_t a) {}
uint32_t CVehicle::GetPanelDamageStatus() { return 0; }
void CVehicle::SetDoorDamageStatus(uint32_t a) {}
uint32_t CVehicle::GetDoorDamageStatus() { return 0; }
void CVehicle::SetLightDamageStatus(uint8_t a) {}
uint8_t CVehicle::GetLightDamageStatus() { return 0; }
uint8_t CVehicle::GetWheelPoppedStatus() { return 0; }
