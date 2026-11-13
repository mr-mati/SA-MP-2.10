#include "../main.h"
#include "patch.h"
#include <sys/mman.h>
#include <unistd.h>
#include <assert.h>
#include <dlfcn.h>

void CHook::UnFuck(uintptr_t addr, size_t len)
{
    size_t pageSize = sysconf(_SC_PAGESIZE);
    uintptr_t start = addr & ~(pageSize - 1);
    uintptr_t end = (addr + len + pageSize - 1) & ~(pageSize - 1);
    size_t alignedLen = end - start;

    if (mprotect((void*)start, alignedLen, PROT_READ | PROT_WRITE | PROT_EXEC) == 0)
        return;

    mprotect((void*)start, alignedLen, PROT_READ | PROT_WRITE);
}

void CHook::InitHookStuff()
{
    lib = dlopen("libGTASA.so", RTLD_LAZY);
}