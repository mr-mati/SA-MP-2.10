#pragma once

#include <vector>
#include "Core/Vector.h"

class CGPS
{
public:
    static bool CalculatePath(float startX, float startY, float targetX, float targetY, std::vector<CVector>& outPath);
    static void SetWaypoint(float x, float y);
    static void ClearWaypoint();
    static bool GetGpsRoutePoints(std::vector<CVector>& outPath);
    static void Process();
    static float GetPlayerHeading();
};
