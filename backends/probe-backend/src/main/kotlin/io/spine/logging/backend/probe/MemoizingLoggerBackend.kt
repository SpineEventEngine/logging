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

package io.spine.logging.backend.probe

import io.spine.logging.backend.LogData
import io.spine.logging.backend.LoggerBackend
import io.spine.logging.Level
import io.spine.logging.compareTo

/**
 * A logger backend that captures all [LogData] instances.
 *
 * This class is mutable and not thread-safe.
 *
 * @see <a href="http://rb.gy/r6jjw">Original Java code</a>
 *   for historical context.
 */
public class MemoizingLoggerBackend(
    override val loggerName: String = "com.example.MyClass"
) : LoggerBackend() {

    private var minLevel = Level.INFO
    private val mutableLogged: MutableList<LogData> = ArrayList()

    /**
     * [LogData] entries captured by this backend.
     */
    public val logged: List<LogData> get() = mutableLogged

    /**
     * Number of [LogData] entries captured by this backend.
     */
    public val loggedCount: Int get() = mutableLogged.size

    /**
     * The last [LogData] captured by this backend.
     *
     * @throws NoSuchElementException if there are no entries
     */
    public val lastLogged: LogData get() = mutableLogged.last()

    /**
     * The first [LogData] captured by this backend.
     *
     * @throws NoSuchElementException if there are no entries
     */
    public val firstLogged: LogData get() = mutableLogged.first()

    /**
     * Sets the current level of this backend.
     */
    public fun setLevel(level: Level) {
        minLevel = level
    }

    override fun isLoggable(level: Level): Boolean = level >= minLevel

    override fun log(data: LogData) {
        mutableLogged.add(data)
    }

    override fun handleError(error: RuntimeException, badData: LogData): Nothing = throw error
}
