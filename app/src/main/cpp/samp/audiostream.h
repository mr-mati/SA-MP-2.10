#pragma once

#include "vendor/bass/bass.h"

class CAudioStream
{
public:
	CAudioStream();

	bool Initialize();

	void Process();

	bool Play(const char* szUrl, float fX, float fY, float fZ, float fRadius, bool bUsePos);
	bool Stop(bool bWaitThread);

private:
	bool m_bInited;
	char m_szUrl[256 + 1];
	float m_fX;
	float m_fY;
	float m_fZ;
	float m_fRadius;
	bool m_bUsePos;
	bool m_bPlaying;
};
