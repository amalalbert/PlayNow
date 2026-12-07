package com.aac.playnow.utils

import android.os.SystemClock

object ConcurrentExecutionGuard {

    private val lock = Any()
    private val lastTimes = mutableMapOf<String, Long>()

    /**
     * Executes a given block of code only if a specified time interval has passed since the last execution for the same key.
     * This is useful for preventing rapid, repeated execution of an operation, such as multiple clicks on a button.
     * The method is synchronized to ensure thread-safe access to the internal tracking map.
     *
     * @param key A unique string identifier for the operation. The interval is tracked on a per-key basis.
     * @param interval The minimum time in milliseconds that must pass between executions for the same key. Defaults to 500ms.
     * @param block The lambda function to be executed if the interval has elapsed.
     */
    @Synchronized
    fun run(
        key: String,
        interval: Long = 500L,
        block: () -> Unit
    ): Boolean {

        val shouldExecute = synchronized(lock) {
            val now = SystemClock.elapsedRealtime()
            val last = lastTimes[key]

            if (last == null || now - last >= interval) {
                lastTimes[key] = now
                true
            } else {
                false
            }
        }

        if (!shouldExecute) return false

        block()
        return true
    }
}