package com.movtery.zalithlauncher.keepalive

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.movtery.zalithlauncher.utils.killProgress
import com.movtery.zalithlauncher.utils.logging.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private const val TAG = "LauncherProcessReaper"

/**
 * Kills the launcher process once the game has taken over, so that its memory is free for the game.
 * The launcher is started again when the game exits.
 */
object LauncherProcessReaper : Application.ActivityLifecycleCallbacks {
    /**
     * Leaves time for the launch flow to release its keep-alive, and for the game process to get
     * what it needs from this one while starting (Shizuku binder)
     */
    private val CHECK_INTERVAL = 5.seconds

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val activities = mutableSetOf<Activity>()
    private var job: Job? = null

    fun initialize(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    /**
     * Call after the game has been started. The process stays alive while background tasks run,
     * and the request is dropped if the user is back in the launcher.
     */
    fun killWhenIdle() {
        job?.cancel()
        job = scope.launch {
            while (true) {
                delay(CHECK_INTERVAL)
                if (activities.any { !it.isFinishing }) return@launch
                if (activities.isEmpty() && TaskKeepAlive.count == 0) break
            }
            Logger.info(TAG, "The game is running, killing the launcher process to free memory")
            killProgress()
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        activities.add(activity)
    }

    override fun onActivityDestroyed(activity: Activity) {
        activities.remove(activity)
    }

    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
}
