#ifndef SAFE_POINTER_H
#define SAFE_POINTER_H

#include <unistd.h>
#include <fcntl.h>
#include <setjmp.h>
#include <stdint.h>
#include <cstddef>
#include <type_traits>
#include <mutex>
#include "main.h"

extern thread_local bool g_bCatchSignal;
extern thread_local sigjmp_buf g_SignalJumpBuf;

inline bool IsValidReadPtr(const void* ptr, size_t size = sizeof(void*)) {
    if (!ptr) return false;
    uintptr_t addr = reinterpret_cast<uintptr_t>(ptr);
#if VER_x32
    addr &= ~1; // Clear Thumb bit
#endif
    if (addr < 0x10000U) return false;

    static thread_local int pipe_fds[2] = {-1, -1};
    if (pipe_fds[0] == -1) {
        if (pipe(pipe_fds) != 0) {
            return true; // Fallback if pipe creation fails
        }
        fcntl(pipe_fds[0], F_SETFL, O_NONBLOCK);
        fcntl(pipe_fds[1], F_SETFL, O_NONBLOCK);
    }

    ssize_t written = write(pipe_fds[1], ptr, size);
    if (written < 0) {
        return false; // EFAULT -> invalid memory pointer!
    }
    char buf[64];
    read(pipe_fds[0], buf, written > 64 ? 64 : written);
    return true;
}

#define SAFE_NATIVE_CALL(call) \
    do { \
        g_bCatchSignal = true; \
        if (sigsetjmp(g_SignalJumpBuf, 1) == 0) { \
            call; \
        } else { \
            FLog("SAFE_NATIVE_CALL: Caught & skipped crash in " #call); \
        } \
        g_bCatchSignal = false; \
    } while(0)

#endif // SAFE_POINTER_H
