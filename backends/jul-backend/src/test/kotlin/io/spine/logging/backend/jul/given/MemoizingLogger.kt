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

package io.spine.logging.backend.jul.given

import io.spine.logging.Level
import io.spine.logging.toJavaLogging
import java.util.logging.Handler
import java.util.logging.Level as JLevel
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * A Java logger that remembers the captured and published log messages.
 *
 * A message is [captured] when it arrives to [Logger.log] method.
 * Then, if it passes [Logger.log] and arrives to handlers, it is [published].
 */
internal class MemoizingLogger(name: String, level: JLevel) : Logger(name, null) {

    /**
     * Creates a new instance with the given [name] and [level].
     */
    constructor(name: String, level: Level) : this(name, level.toJavaLogging())

    /**
     * Contains the message from the last call to [MemoizingLogger.log].
     */
    var captured: String? = null
        private set

    /**
     * Contains the message from the last call to handlers of this logger.
     *
     * This property would have a message only if it has been passed down
     * to handlers by [Logger.log] method.
     */
    var published: String? = null
        private set

    init {
        val handler = TestHandler()
        setLevel(level)
        addHandler(handler)
    }

    override fun log(record: LogRecord) {
        captured = record.message
        super.log(record)
    }

    /**
     * A handler that returns the message back to the outer [MemoizingLogger].
     */
    private inner class TestHandler : Handler() {

        override fun publish(record: LogRecord) {
            published = record.message
        }

        override fun flush() {
            // no-op
        }

        override fun close() {
            // no-op
        }
    }
}
