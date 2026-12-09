package com.movtery.zalithlauncher.fpsmeter;

import android.os.Bundle;

/** Runs inside the Shizuku user service, with the shell identity */
interface IHardwareStatsService {
    /** Reserved transaction code Shizuku calls to stop the service */
    void destroy() = 16777114;

    /** Reads the values selected by the mask; unreadable values are left out of the result */
    Bundle sample(int mask) = 1;
}
