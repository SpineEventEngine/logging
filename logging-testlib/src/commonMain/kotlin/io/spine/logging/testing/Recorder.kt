/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.logging.testing

import io.spine.logging.Level

/**
 * Executes logging test [action] with the started [recorder].
 * Stops the recorder after the action completes or fails.
 */
public fun checkLogging(recorder: Recorder, action: Recorder.() -> Unit) {
    try {
        recorder.start()
        recorder.action()
    } finally {
        recorder.stop()
    }
}

/**
 * Executes logging test [action] with the started [recorders].
 * Stops all the recorders after the action completes or fails.
 */
public fun checkLogging(recorders: List<Recorder>, action: (List<Recorder>) -> Unit) {
    try {
        recorders.forEach { it.start() }
        action(recorders)
    } finally {
        recorders.forEach { it.stop() }
    }
}

/**
 * Records [LogData] after the method [start] called.
 *
 * Implementing classes should tap into an underlying logging framework to
 * intercept logging instructions with the [minLevel] or above.
 */
public abstract class Recorder(protected val minLevel: Level) {

    private val mutableRecords: MutableList<LogData> = mutableListOf()

    /**
     * Contains log data collected so far.
     *
     * Is always empty before [start] and after [stop].
     */
    public val records: List<LogData>
        get() = mutableRecords

    protected fun append(data: LogData) {
        mutableRecords.add(data)
    }

    /**
     * Removes records accumulated by the time of the call.
     */
    protected fun clear(): Unit = mutableRecords.clear()

    /**
     * Starts the recording.
     *
     * @see [stop]
     */
    public abstract fun start()

    /**
     * Stops the recording.
     *
     * @see [start]
     */
    public abstract fun stop()
}
