//
// Created by maks on 19.06.2023.
//

#define _GNU_SOURCE // we are GNU GPLv3

#include <linux/limits.h>
#include <stdbool.h>
#include <unistd.h>
#include <stdio.h>
#include <fcntl.h>
#include <stdlib.h>
#include <sched.h>
#include <string.h>
#include <errno.h>

#include "bigcoreaffinity.h"

static unsigned long read_max_freq(long cpu_core) {
    char path_buffer[PATH_MAX];
    char freq_buffer[32];
    snprintf(path_buffer, PATH_MAX, "/sys/devices/system/cpu/cpu%li/cpufreq/cpuinfo_max_freq", cpu_core);
    int fd = open(path_buffer, O_RDONLY);
    if (fd == -1) return 0;
    ssize_t read_count = read(fd, freq_buffer, sizeof(freq_buffer) - 1);
    close(fd);
    if (read_count <= 0) return 0;
    freq_buffer[read_count] = 0;
    return strtoul(freq_buffer, NULL, 10);
}

// Big cores are all cores clocked higher than the slowest cluster.
static void pin_to_big_cores(void) {
    unsigned long freqs[CPU_SETSIZE];
    unsigned long min_freq = 0;
    long cpu_count = sysconf(_SC_NPROCESSORS_CONF);
    if (cpu_count > CPU_SETSIZE) cpu_count = CPU_SETSIZE;

    for (long i = 0; i < cpu_count; i++) {
        freqs[i] = read_max_freq(i);
        if (freqs[i] != 0 && (min_freq == 0 || freqs[i] < min_freq)) min_freq = freqs[i];
    }

    cpu_set_t big_cores;
    CPU_ZERO(&big_cores);
    for (long i = 0; i < cpu_count; i++) {
        if (freqs[i] > min_freq) CPU_SET(i, &big_cores);
    }

    if (CPU_COUNT(&big_cores) == 0) {
        printf("bigcore: no distinct big cores found, affinity unchanged\n");
        return;
    }
    if (sched_setaffinity(0, sizeof(big_cores), &big_cores) != 0) {
        printf("bigcore: setting affinity failed: %s\n", strerror(errno));
    } else {
        printf("bigcore: render thread pinned to %d big cores\n", CPU_COUNT(&big_cores));
    }
}

void bigcore_apply_to_render_thread(void) {
    static _Thread_local bool applied = false;
    if (applied) return;
    applied = true;

    const char *enabled = getenv("POJAV_BIG_CORE_AFFINITY");
    if (enabled != NULL && strcmp(enabled, "1") == 0) pin_to_big_cores();
}
