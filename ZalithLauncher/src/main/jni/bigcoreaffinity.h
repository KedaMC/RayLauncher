#pragma once

// Pins the calling thread to the big cores, once per thread, when POJAV_BIG_CORE_AFFINITY=1.
void bigcore_apply_to_render_thread(void);
