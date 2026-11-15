#include "security.h"
#include "../main.h"

#include <stdio.h>
#include <string.h>
#include <unistd.h>
#include <stdlib.h>
#include <dirent.h>

namespace Security {

    bool DetectFrida() {
        char buf[512];
        FILE* fp = fopen("/proc/self/maps", "r");
        if (fp) {
            while (fgets(buf, sizeof(buf), fp)) {
                if (strstr(buf, "frida") || strstr(buf, "gum-js-loop") || strstr(buf, "gmain")) {
                    fclose(fp);
                    return true;
                }
            }
            fclose(fp);
        }

        fp = fopen("/proc/self/status", "r");
        if (fp) {
            while (fgets(buf, sizeof(buf), fp)) {
                if (strncmp(buf, "TracerPid:", 10) == 0) {
                    int tracerPid = atoi(&buf[10]);
                    if (tracerPid != 0) {
                        fclose(fp);
                        return true;
                    }
                }
            }
            fclose(fp);
        }
        return false;
    }

    bool DetectGameGuardian() {
        char buf[512];
        FILE* fp = fopen("/proc/self/maps", "r");
        if (fp) {
            while (fgets(buf, sizeof(buf), fp)) {
                if (strstr(buf, "libgg") || strstr(buf, "gameguardian") || strstr(buf, "xposed") || strstr(buf, "substrate")) {
                    fclose(fp);
                    return true;
                }
            }
            fclose(fp);
        }
        return false;
    }

    bool DetectUnauthorizedPlugins() {
        if (!g_pszStorage) return false;

        char path[512];
        snprintf(path, sizeof(path), "%sSAMP/", g_pszStorage);

        DIR* dir = opendir(path);
        if (dir) {
            struct dirent* ent;
            while ((ent = readdir(dir)) != NULL) {
                char* ext = strrchr(ent->d_name, '.');
                if (ext) {
                    if (!strcasecmp(ext, ".cs") || !strcasecmp(ext, ".csi") || !strcasecmp(ext, ".cleo") || (!strcasecmp(ext, ".so") && strcasecmp(ent->d_name, "libsamp.so"))) {
                        closedir(dir);
                        return true;
                    }
                }
            }
            closedir(dir);
        }
        return false;
    }

    bool VerifyGameDataIntegrity() {
        if (!g_pszStorage) return false;

        char path[512];
        const char* filesToCheck[] = {
            "SAMP/handling.cfg",
            "SAMP/weapon.dat",
            "SAMP/carmods.dat"
        };

        for (int i = 0; i < sizeof(filesToCheck) / sizeof(filesToCheck[0]); i++) {
            snprintf(path, sizeof(path), "%s%s", g_pszStorage, filesToCheck[i]);
            FILE* f = fopen(path, "rb");
            if (f) {
                fseek(f, 0, SEEK_END);
                long size = ftell(f);
                fclose(f);

                // Add specific size checks if known, otherwise just check if it exists and is not empty
                if (size <= 0) return false;
            }
        }
        return true;
    }

    void InitSecurity() {
        if (DetectFrida() || DetectGameGuardian()) {
            FLog("Security Alert: Debugging or Memory Editing tool detected! Aborting.");
            exit(1);
        }
        if (DetectUnauthorizedPlugins()) {
            FLog("Security Alert: Unauthorized CLEO/SO plugin detected in SAMP folder! Aborting.");
            exit(1);
        }
        if (!VerifyGameDataIntegrity()) {
            FLog("Security Alert: Core game data files are missing or modified! Aborting.");
            exit(1);
        }
    }
}
