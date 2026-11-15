#pragma once

#include <stdint.h>
#include <string>

namespace Security {

    void InitSecurity();

    bool DetectFrida();
    bool DetectGameGuardian();
    bool DetectUnauthorizedPlugins();
    bool VerifyGameDataIntegrity();
}
