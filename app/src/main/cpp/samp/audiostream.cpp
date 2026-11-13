#include <memory>
#include <unistd.h>
#include <cmath>
#include <algorithm>
#include "audiostream.h"
#include "log.h"
#include "game/game.h"
#include "../main.h"
#include "../vendor/bass/bass.h"
#include "java/jniutil.h"

extern CGame* pGame;
extern CJavaWrapper* pJavaWrapper;

static HSTREAM bassStream = 0;
static char g_szAudioStreamUrl[256+1];
static float g_fAudioStreamX = 0.0f;
static float g_fAudioStreamY = 0.0f;
static float g_fAudioStreamZ = 0.0f;
static float g_fAudioStreamRadius = 0.0f;
static bool g_audioStreamUsePos = false;
static bool g_bAudioStreamStop = false;
static bool g_bAudioStreamThreadWorked = false;
static bool g_bUseJniFallback = false;

void* audioStreamThread(void*)
{
	g_bAudioStreamThreadWorked = true;
	g_bUseJniFallback = false;

	if (bassStream)
	{
		BASS_StreamFree(bassStream);
		bassStream = 0;
	}

	bassStream = BASS_StreamCreateURL(g_szAudioStreamUrl, 0, BASS_STREAM_AUTOFREE, 0, 0);
	if (!bassStream)
	{
		bassStream = BASS_StreamCreateURL(g_szAudioStreamUrl, 0, 0, 0, 0);
	}

	if (bassStream)
	{
		BASS_ChannelSetAttribute(bassStream, BASS_ATTRIB_VOL, 1.0f);
		BASS_ChannelPlay(bassStream, 0);
	}
	else
	{
		int err = BASS_ErrorGetCode();
		FLog("BASS_StreamCreateURL error: %d for URL: %s - using Android MediaPlayer JNI fallback", err, g_szAudioStreamUrl);
		g_bUseJniFallback = true;
		if (pJavaWrapper) {
			pJavaWrapper->PlayUrlStream(g_szAudioStreamUrl);
		}
	}

	while (!g_bAudioStreamStop)
	{
		usleep(20000);
	}

	if (bassStream)
	{
		BASS_ChannelStop(bassStream);
		BASS_StreamFree(bassStream);
		bassStream = 0;
	}

	if (g_bUseJniFallback)
	{
		if (pJavaWrapper) {
			pJavaWrapper->StopUrlStream();
		}
		g_bUseJniFallback = false;
	}

	g_bAudioStreamThreadWorked = false;
	pthread_exit(0);
}

CAudioStream::CAudioStream()
{
	m_bInited = false;
	m_bPlaying = false;
	m_bUsePos = false;
	m_fX = 0.0f;
	m_fY = 0.0f;
	m_fZ = 0.0f;
	m_fRadius = 0.0f;
	memset(m_szUrl, 0, sizeof(m_szUrl));
}

bool CAudioStream::Initialize()
{
	bassStream = 0;

	if (BASS_ErrorGetCode() == BASS_ERROR_INIT || BASS_IsStarted() == 0)
	{
		if (!BASS_Init(-1, 44100, 0, nullptr, nullptr)) {
			int err = BASS_ErrorGetCode();
			if (err != BASS_ERROR_ALREADY) {
				FLog("BASS_Init error: %d", err);
			}
		}
		BASS_Start();
	}

	BASS_SetConfigPtr(BASS_CONFIG_NET_AGENT, "Mozilla/5.0 (Android; Mobile) SAMP/0.3.7");
	BASS_SetConfig(BASS_CONFIG_NET_PLAYLIST, 1);
	BASS_SetConfig(BASS_CONFIG_NET_TIMEOUT, 10000);
	BASS_SetConfig(BASS_CONFIG_NET_PREBUF, 0);

	m_bInited = true;
	return true;
}

void CAudioStream::Process()
{
	if (!m_bInited || !m_bPlaying || !g_bAudioStreamThreadWorked) return;

	float fVol = 1.0f;

	if (pGame && pGame->IsGamePaused())
	{
		fVol = 0.0f;
	}
	else if (m_bUsePos)
	{
		CPlayerPed* pLocalPed = pGame ? pGame->FindPlayerPed() : nullptr;
		if (pLocalPed && pLocalPed->m_pPed)
		{
			CVector vecPlayerPos = pLocalPed->m_pPed->GetPosition();
			CVector vecStreamPos(m_fX, m_fY, m_fZ);
			CVector vecDiff;
			vecDiff.x = vecStreamPos.x - vecPlayerPos.x;
			vecDiff.y = vecStreamPos.y - vecPlayerPos.y;
			vecDiff.z = vecStreamPos.z - vecPlayerPos.z;
			float fDist = vecDiff.Magnitude();

			if (m_fRadius > 0.1f) {
				if (fDist <= m_fRadius) {
					fVol = std::clamp(1.0f - (fDist / m_fRadius), 0.0f, 1.0f);
				} else {
					fVol = 0.0f;
				}
			}
		}
	}

	if (bassStream)
	{
		BASS_ChannelSetAttribute(bassStream, BASS_ATTRIB_VOL, fVol);
	}

	if (g_bUseJniFallback && pJavaWrapper)
	{
		pJavaWrapper->SetUrlStreamVolume(fVol);
	}
}

bool CAudioStream::Play(const char* szUrl, float fX, float fY, float fZ, float fRadius, bool bUsePos)
{
	FLog("Play: %s (pos: %.2f, %.2f, %.2f, radius: %.2f, usePos: %d)", szUrl, fX, fY, fZ, fRadius, bUsePos);

	if (!m_bInited) return false;
	Stop(true);

	memset(m_szUrl, 0, sizeof(m_szUrl));
	strncpy(m_szUrl, szUrl, 256);
	m_fX = fX;
	m_fY = fY;
	m_fZ = fZ;
	m_fRadius = fRadius;
	m_bUsePos = bUsePos;
	m_bPlaying = true;

	memset(g_szAudioStreamUrl, 0, sizeof(g_szAudioStreamUrl));
	strncpy(g_szAudioStreamUrl, szUrl, 256);

	g_fAudioStreamX = fX;
	g_fAudioStreamY = fY;
	g_fAudioStreamZ = fZ;
	g_fAudioStreamRadius = fRadius;
	g_audioStreamUsePos = bUsePos;

	g_bAudioStreamStop = false;

	pthread_t thread;
	pthread_create(&thread, 0, audioStreamThread, 0);
	return true;
}

bool CAudioStream::Stop(bool bWaitThread)
{
	FLog("Stop: %s", m_szUrl);
	if (!m_bInited || !m_bPlaying)
		return false;

	m_bPlaying = false;
	g_bAudioStreamStop = true;

	if (bWaitThread)
	{
		int timeout = 0;
		while (g_bAudioStreamThreadWorked && timeout < 2500) {
			usleep(200);
			timeout += 2;
		}
	}

	if (bassStream) {
		BASS_StreamFree(bassStream);
		bassStream = 0;
	}

	if (g_bUseJniFallback) {
		if (pJavaWrapper) {
			pJavaWrapper->StopUrlStream();
		}
		g_bUseJniFallback = false;
	}

	return true;
}
