#include "WidgetRadar.h"
#include "vendor/armhook/patch.h"
#include "../../java/jniutil.h"

extern CJavaWrapper* pJavaWrapper;

void (*CWidgetRadar__Update)(CWidgetRadar* thiz);
void CWidgetRadar__Update_hook(CWidgetRadar* thiz)
{
    if (thiz) {
        CVector2D vecTouch;
        if (thiz->IsReleased(&vecTouch)) {
            if (pJavaWrapper) {
                pJavaWrapper->ShowMap();
            }
            return; // Intercept: Open custom overlay map without triggering singleplayer pause menu / AFK!
        }
    }
    if (CWidgetRadar__Update) {
        CWidgetRadar__Update(thiz);
    }
}

void CWidgetRadar::InjectHooks() {
    CHook::InlineHook("_ZN12CWidgetRadar6UpdateEv", &CWidgetRadar__Update_hook, &CWidgetRadar__Update);
}
