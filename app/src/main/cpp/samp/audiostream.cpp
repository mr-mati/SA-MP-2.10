#include <memory>
#include <unistd.h>
#include "audiostream.h"
#include "log.h"
#include "game/game.h"
#include "../main.h"
#include "../vendor/bass/bass.h"

extern CGame* pGame;

HSTREAM bassStream = 0;
char g_szAudioStreamUrl[256+1];
float g_fAudioStreamX;
float g_fAudioStreamY;
float g_fAudioStreamZ;
float g_fAudioStreamRadius;
bool g_audioStreamUsePos;
bool g_bAudioStreamStop;
bool g_bAudioStreamThreadWorked;

void* audioStreamThread(void*)
{
	g_bAudioStreamThreadWorked = true;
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
		FLog("AudioStream create error: %d", BASS_ErrorGetCode());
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
	g_bAudioStreamThreadWorked = false;
	pthread_exit(0);
}

CAudioStream::CAudioStream()
{
	m_bInited = false;
}

bool CAudioStream::Initialize()
{
	bassStream = 0;

	if (BASS_ErrorGetCode() == BASS_ERROR_INIT || BASS_IsStarted() == 0)
	{
		BASS_Init(-1, 44100, 0, nullptr, nullptr);
		BASS_Start();
	}

	BASS_SetConfigPtr(BASS_CONFIG_NET_AGENT, "SA-MP/0.3");
	BASS_SetConfig(BASS_CONFIG_NET_PLAYLIST, 1);
	BASS_SetConfig(BASS_CONFIG_NET_TIMEOUT, 10000);
	BASS_SetConfig(BASS_CONFIG_NET_PREBUF, 0);

	m_bInited = true;
	return true;
}

void CAudioStream::Process()
{
	if (g_bAudioStreamThreadWorked && bassStream)
	{
		if (pGame && pGame->IsGamePaused())
		{
			BASS_ChannelSetAttribute(bassStream, BASS_ATTRIB_VOL, 0.0f);
		}
		else
		{
			BASS_ChannelSetAttribute(bassStream, BASS_ATTRIB_VOL, 1.0f);
		}
	}
}

bool CAudioStream::Play(const char* szUrl, float fX, float fY, float fZ, float fRadius, bool bUsePos)
{
	FLog("Play: %s", szUrl);

	if (!m_bInited) return false;
	Stop(true);

	if (bassStream)
	{
		BASS_ChannelStop(bassStream);
		bassStream = 0;
	}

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
// 0.3.7
bool CAudioStream::Stop(bool bWaitThread)
{
	FLog("Stop: %s", g_szAudioStreamUrl);
	if (!m_bInited || !g_bAudioStreamThreadWorked)
		return false;

	g_bAudioStreamStop = true;

	if (bWaitThread)
	{
		while (g_bAudioStreamThreadWorked)
			usleep(200);
	}

	BASS_StreamFree(bassStream);
	bassStream = 0;
	return true;
}