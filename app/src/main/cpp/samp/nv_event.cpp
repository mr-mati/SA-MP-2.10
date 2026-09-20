#include "nv_event.h"

#include "main.h"
#include "game/RW/RenderWare.h"
#include "game/game.h"
#include "net/netgame.h"
#include <list>
#include <queue>

static std::mutex g_EventMutex;
static std::queue<NVEvent> g_pEvents;

static void NVEventInsertNewest(NVEvent& ev)
{
	std::lock_guard<std::mutex> lock(g_EventMutex);
	g_pEvents.push(ev);
}

bool NVEventGetNextEvent(NVEvent* ev)
{
	std::lock_guard<std::mutex> lock(g_EventMutex);

	if (g_pEvents.empty())
		return false;

	auto& pPopped = g_pEvents.front();
	memcpy(ev, &pPopped, sizeof(NVEvent));
	g_pEvents.pop();

	return true;
}

extern "C"
{
	JNIEXPORT jboolean JNICALL Java_com_nvidia_devtech_NvEventQueueActivity_customMultiTouchEvent(JNIEnv* env, jobject thiz, jint action,
		jint pointer, jint x1, jint y1, jint x2, jint y2, jint x3, jint y3)
	{
		NVEvent ev;
		ev.m_type = NV_EVENT_MULTITOUCH;

		int actionMasked = action & 0xFF; // MotionEvent.ACTION_MASK
		if (actionMasked == 1) // AMOTION_EVENT_ACTION_UP (1)
		{
			ev.m_data.m_multi.m_action = NV_MULTITOUCH_UP;
		}
		else if (actionMasked == 0 || actionMasked == 5) // AMOTION_EVENT_ACTION_DOWN (0) / ACTION_POINTER_DOWN (5)
		{
			ev.m_data.m_multi.m_action = NV_MULTITOUCH_DOWN;
		}
		else if (actionMasked == 6) // AMOTION_EVENT_ACTION_POINTER_UP (6)
		{
			ev.m_data.m_multi.m_action = NV_MULTITOUCH_UP;
		}
		else if (actionMasked == 3) // AMOTION_EVENT_ACTION_CANCEL (3)
		{
			ev.m_data.m_multi.m_action = NV_MULTITOUCH_CANCEL;
		}
		else
		{
			ev.m_data.m_multi.m_action = NV_MULTITOUCH_MOVE;
		}

		ev.m_data.m_multi.m_action =
			(NVMultiTouchEventType)(ev.m_data.m_multi.m_action | (pointer << NV_MULTITOUCH_POINTER_SHIFT));
		ev.m_data.m_multi.m_x1 = x1;
		ev.m_data.m_multi.m_y1 = y1;
		ev.m_data.m_multi.m_x2 = x2;
		ev.m_data.m_multi.m_y2 = y2;
		ev.m_data.m_multi.m_x3 = x3;
		ev.m_data.m_multi.m_y3 = y3;

		NVEventInsertNewest(ev);

		return JNI_TRUE;
	}
}
