#include "main.h"
#include "game/game.h"
#include "game/RW/RenderWare.h"
#include "net/netgame.h"
#include "gui/gui.h"
#include "playertags.h"
#include "util/CUtil.h"
#include "game/World.h"

extern CGame* pGame;
extern CNetGame* pNetGame;

CPlayerTags::CPlayerTags()
{
	FLog("Loading AFK icon..");
	m_pAFKIconTexture = CUtil::LoadTextureFromDB("samp", "afk_icon");
    FLog("Loading AFK icon1..");
	m_pMicroIconTexture = CUtil::LoadTextureFromDB("samp", "afk_icon");
    FLog("Loading AFK icon2..");
}

CPlayerTags::~CPlayerTags() {}

void CPlayerTags::Render(ImGuiRenderer* renderer)
{
	RwMatrix matLocal, matPlayer;
	int dwHitEntity;
	char szNickBuf[64];

	static CCamera& TheCamera = *reinterpret_cast<CCamera*>(g_libGTASA + (VER_x32 ? 0x00951FA8 : 0xBBA8D0));

	std::vector<CVector> renderedPositions;

	if (pNetGame && pNetGame->m_pNetSet && pNetGame->m_pNetSet->bShowNameTags)
	{
		CPlayerPool* pPlayerPool = pNetGame->GetPlayerPool();
		CPlayerPed* pLocalPed = pGame->FindPlayerPed();
		if (!pPlayerPool || !pLocalPed || !pLocalPed->m_pPed) return;

		matLocal = pLocalPed->m_pPed->GetMatrix().ToRwMatrix();

		const PLAYERID lastPlayerId = pPlayerPool->GetLastPlayerID();
		for (PLAYERID playerId = 0; playerId <= lastPlayerId; playerId++)
		{
			if (!pPlayerPool->GetSlotState(playerId)) continue;
			if (pPlayerPool->GetLocalPlayerID() == playerId) continue;

			CRemotePlayer* pRemotePlayer = pPlayerPool->GetAt(playerId);
			if (!pRemotePlayer || !pRemotePlayer->IsActive() || !pRemotePlayer->m_bShowNameTag || pRemotePlayer->IsNPC())
				continue;

			int playerState = pRemotePlayer->GetState();
			if (playerState != PLAYER_STATE_ONFOOT && playerState != PLAYER_STATE_DRIVER &&
				playerState != PLAYER_STATE_PASSENGER && playerState != PLAYER_STATE_WASTED)
			{
				continue;
			}

			if (playerState == PLAYER_STATE_SPAWNED || pRemotePlayer->GetLastRecvTick() == 0)
				continue;

			CPlayerPed* pRemotePed = pRemotePlayer->GetPlayerPed();
			if (!pRemotePed || !pRemotePed->m_pPed || !pRemotePed->m_pPed->m_pRwObject || !pRemotePed->m_pPed->IsAdded())
				continue;

			float fDistFromCam = pRemotePed->m_pPed->GetDistanceFromCamera();
			if (fDistFromCam > pNetGame->m_pNetSet->fNameTagDrawDistance)
				continue;

			matPlayer = pRemotePed->m_pPed->GetMatrix().ToRwMatrix();

			// Ignore players at origin (0, 0, 0)
			if (fabs(matPlayer.pos.x) < 0.01f && fabs(matPlayer.pos.y) < 0.01f && fabs(matPlayer.pos.z) < 0.01f)
				continue;

			CVector vecPos;
			vecPos.x = matPlayer.pos.x;
			vecPos.y = matPlayer.pos.y;
			vecPos.z = matPlayer.pos.z + 1.05f;

			dwHitEntity = 1;
			if (pNetGame->m_pNetSet->bNameTagLOS)
			{
				dwHitEntity = CWorld::GetIsLineOfSightClear(vecPos, TheCamera.GetPosition(), true, false, false, true, false, false, false);
			}

			if (!pNetGame->m_pNetSet->bNameTagLOS || dwHitEntity)
			{
				snprintf(szNickBuf, sizeof(szNickBuf), "%s (%d)", pPlayerPool->GetPlayerName(playerId), playerId);
				this->Draw(renderer, &vecPos, szNickBuf,
					pRemotePlayer->GetPlayerColor(),
					fDistFromCam,
					pRemotePlayer->m_fReportedHealth,
					pRemotePlayer->m_fReportedArmour,
					pRemotePlayer->m_bIsAFK,
					false);
			}
		}
	}
}

void CPlayerTags::Draw(ImGuiRenderer* renderer, CVector* vec, const char* szNick, uint32_t dwColor, float fDist, float fHealth, float fArmour, bool bAfk, bool bMicro)
{
	CVector vecTagPos;

	vecTagPos.x = vec->x;
	vecTagPos.y = vec->y;
	vecTagPos.z = vec->z;
	vecTagPos.z += 0.25f + (fDist * 0.0475f);

	CVector vecOut{0.0f, 0.0f, 0.0f};
	// CSprite::CalcScreenCoors returns bool: true if visible on screen, false if offscreen/behind camera
	bool bVisible = ((bool (*)(CVector*, CVector*, float*, float*, bool, bool))(g_libGTASA + (VER_x32 ? 0x005C57E8 + 1 : 0x6E9DF8)))(&vecTagPos, &vecOut, 0, 0, 0, 0);

	if (!bVisible || vecOut.z < 1.0f || vecOut.x < -200.0f || vecOut.x > 3000.0f || vecOut.y < -200.0f || vecOut.y > 3000.0f) return;

	// name (id)
	ImVec2 pos = ImVec2(vecOut.x, vecOut.y);
	//pos.x -= ImGui::CalcTextSize(szNick).x / 2;
	//ImGuiEx::AddOutlinedText(ImGui::GetBackgroundDrawList(), pos, __builtin_bswap32(dwColor | (0x000000FF)), true, szNick);
	pos.x -= renderer->calculateTextSize(szNick, UISettings::fontSize() / 2).x / 2;
	renderer->drawText(pos, __builtin_bswap32(dwColor | (0x000000FF)), std::string(szNick), true, UISettings::fontSize() / 2);


	// Health bar
	if (fHealth < 0.0f) return;
	vecOut.x = (float)((int)vecOut.x);
	vecOut.y = (float)((int)vecOut.y);

	ImColor HealthBarBDRColor = ImColor(0x00, 0x64, 0x95, 0xED);
	ImColor HealthBarColor = ImColor(0xB9, 0x22, 0x28, 0xFF);
	ImColor HealthBarBGColor = ImColor(0x4B, 0x0B, 0x14, 0xFF);

	//float fWidth = (UISettings::fontSize() / 2) * 3;
	//float fHeight = (UISettings::fontSize() / 2) * 0.f;
	//float fOutline = 2.0f;

	float fWidth = UISettings::nametagBarSize().x;
	float fHeight = UISettings::nametagBarSize().y;
	float fOutline = UISettings::outlineSize();


	ImVec2 HealthBarBDR1;
	ImVec2 HealthBarBDR2;
	ImVec2 HealthBarBG1;
	ImVec2 HealthBarBG2;
	ImVec2 HealthBar1;
	ImVec2 HealthBar2;

	// top left
	HealthBarBDR1.x = vecOut.x - ((fWidth / 2) + fOutline);
	HealthBarBDR1.y = vecOut.y + ((UISettings::fontSize() / 2) * 1.2f);
	// bottom right
	HealthBarBDR2.x = vecOut.x + ((fWidth / 2) + fOutline);
	HealthBarBDR2.y = vecOut.y + ((UISettings::fontSize() / 2) * 1.2f) + fHeight;

	// top left
	HealthBarBG1.x = HealthBarBDR1.x + fOutline;
	HealthBarBG1.y = HealthBarBDR1.y + fOutline;
	// bottom right
	HealthBarBG2.x = HealthBarBDR2.x - fOutline;
	HealthBarBG2.y = HealthBarBDR2.y - fOutline;
	// top left
	HealthBar1.x = HealthBarBG1.x;
	HealthBar1.y = HealthBarBG1.y;
	// bottom right
	HealthBar2.y = HealthBarBG2.y;

	if (fHealth > 100.0f)
		fHealth = 100.0f;

	fHealth *= fWidth / 100.0f;
	fHealth -= (fWidth / 2);
	HealthBar2.x = vecOut.x + fHealth;

	float offsetY = 13.0f;//fHeight / 3;

	if (fArmour > 0.0f)
	{
		HealthBarBDR1.y += offsetY;//13.0f;
		HealthBarBDR2.y += offsetY;//13.0f;
		HealthBarBG1.y += offsetY;//13.0f;
		HealthBarBG2.y += offsetY;//13.0f;
		HealthBar1.y += offsetY;//13.0f;
		HealthBar2.y += offsetY;//13.0f;
	}

	ImGui::GetBackgroundDrawList()->AddRectFilled(HealthBarBDR1, HealthBarBDR2, HealthBarBDRColor);
	ImGui::GetBackgroundDrawList()->AddRectFilled(HealthBarBG1, HealthBarBG2, HealthBarBGColor);
	ImGui::GetBackgroundDrawList()->AddRectFilled(HealthBar1, HealthBar2, HealthBarColor);

	// Armour Bar
	if (fArmour > 0.0f)
	{
		HealthBarBDR1.y -= offsetY;//13.0f;
		HealthBarBDR2.y -= offsetY;//13.0f;
		HealthBarBG1.y -= offsetY;//13.0f;
		HealthBarBG2.y -= offsetY;//13.0f;
		HealthBar1.y -= offsetY;//13.0f;
		HealthBar2.y -= offsetY;//13.0f;

		HealthBarColor = ImColor(200, 200, 200, 255);
		HealthBarBGColor = ImColor(40, 40, 40, 255);

		if (fArmour > 100.0f)
			fArmour = 100.0f;

		fArmour *= fWidth / 100.0f;
		fArmour -= (fWidth / 2);
		HealthBar2.x = vecOut.x + fArmour;

		ImGui::GetBackgroundDrawList()->AddRectFilled(HealthBarBDR1, HealthBarBDR2, HealthBarBDRColor);
		ImGui::GetBackgroundDrawList()->AddRectFilled(HealthBarBG1, HealthBarBG2, HealthBarBGColor);
		ImGui::GetBackgroundDrawList()->AddRectFilled(HealthBar1, HealthBar2, HealthBarColor);
	}

	ImVec2 a = ImVec2(HealthBarBDR1.x - ((UISettings::fontSize() / 2) * 1.4f), HealthBarBDR1.y);
	ImVec2 b = ImVec2(a.x + ((UISettings::fontSize() / 2) * 1.3f), a.y + ((UISettings::fontSize() / 2) * 1.3f));

	// micro icon
	if (bMicro && m_pMicroIconTexture && m_pMicroIconTexture->raster)
	{
		ImGui::GetBackgroundDrawList()->AddImage((ImTextureID)m_pMicroIconTexture->raster, a, b);
	}

	// AFK icon
	if (bAfk && m_pAFKIconTexture && m_pAFKIconTexture->raster)
	{
		ImVec2 a = ImVec2(HealthBarBDR1.x - ((UISettings::fontSize() / 2) * 1.4f), HealthBarBDR1.y);
		ImVec2 b = ImVec2(a.x + ((UISettings::fontSize() / 2) * 1.3f), a.y + ((UISettings::fontSize() / 2) * 1.3f));
		ImGui::GetBackgroundDrawList()->AddImage((ImTextureID)m_pAFKIconTexture->raster, a, b);
	}
}