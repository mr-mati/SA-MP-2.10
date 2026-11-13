#include "../main.h"
#include "GPS.h"
#include "game/game.h"
#include "net/netgame.h"
#include "vendor/armhook/patch.h"
#include "World.h"
#include <cmath>

extern CGame* pGame;
extern CNetGame* pNetGame;

static bool bWaypointActive = false;
static float fWaypointX = 0.0f;
static float fWaypointY = 0.0f;

void CGPS::SetWaypoint(float x, float y)
{
    fWaypointX = x;
    fWaypointY = y;
    bWaypointActive = true;

    // Send RPC_MapMarker to SA-MP server if connected
    if (pNetGame && pNetGame->GetGameState() == GAMESTATE_CONNECTED) {
        float fFindZ = CWorld::FindGroundZForCoord(x, y) + 1.5f;
        RakNet::BitStream bsSend;
        bsSend.Write(x);
        bsSend.Write(y);
        bsSend.Write(fFindZ);
        pNetGame->GetRakClient()->RPC(&RPC_MapMarker, &bsSend, HIGH_PRIORITY, RELIABLE, 0, false, UNASSIGNED_NETWORK_ID, nullptr);
    }
}

void CGPS::ClearWaypoint()
{
    bWaypointActive = false;
}

void CGPS::Process()
{
    if (!bWaypointActive) return;

    CPlayerPed* pLocalPed = pGame ? pGame->FindPlayerPed() : nullptr;
    if (pLocalPed && pLocalPed->m_pPed) {
        CVector playerPos = pLocalPed->m_pPed->GetPosition();
        float dx = playerPos.x - fWaypointX;
        float dy = playerPos.y - fWaypointY;
        float distSq = dx * dx + dy * dy;

        // Auto-arrival: when within 15.0 meters of target waypoint
        if (distSq <= (15.0f * 15.0f)) {
            ClearWaypoint();
        }
    }
}

bool CGPS::CalculatePath(float startX, float startY, float targetX, float targetY, std::vector<CVector>& outPath)
{
    outPath.clear();
    // Pathfinding is executed safely in Kotlin (SanAndreasRoadGraph) to prevent JNI thread crashes
    return false;
}

bool CGPS::GetGpsRoutePoints(std::vector<CVector>& outPath)
{
    outPath.clear();
    Process();

    if (!bWaypointActive) return false;
    return false;
}

float CGPS::GetPlayerHeading()
{
    CPlayerPed* pLocalPed = pGame ? pGame->FindPlayerPed() : nullptr;
    if (pLocalPed && pLocalPed->m_pPed) {
        RwMatrix mat = pLocalPed->m_pPed->GetMatrix().ToRwMatrix();
        float fHeading = atan2(-mat.up.x, mat.up.y) * (180.0f / 3.14159265f);
        if (fHeading < 0.0f) fHeading += 360.0f;
        return fHeading;
    }
    return 0.0f;
}
