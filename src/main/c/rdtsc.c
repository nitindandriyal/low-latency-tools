// src/main/c/rdtsc.c
#include <jni.h>
#include <stdint.h>

#ifdef _WIN32
#include <intrin.h>
#endif

JNIEXPORT jlong JNICALL Java_com_common_tools_CachedNanoClock_nativeRdtsc(JNIEnv* env, jclass cls) {
#ifdef _WIN32
    return __rdtsc();
#else
    unsigned int lo, hi;
    __asm__ __volatile__("rdtsc" : "=a"(lo), "=d"(hi));
    return ((uint64_t)hi << 32) | lo;
#endif
}