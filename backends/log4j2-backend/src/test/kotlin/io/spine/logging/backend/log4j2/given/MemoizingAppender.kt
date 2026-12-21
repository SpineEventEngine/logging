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

package io.spine.logging.backend.log4j2.given

import org.apache.logging.log4j.core.LogEvent
import org.apache.logging.log4j.core.appender.AbstractAppender
import org.apache.logging.log4j.core.layout.PatternLayout.createDefaultLayout

/**
 * A Log4j event appender that remembers the received events.
 *
 * Until [AbstractAppender] is in Java, it is impossible to use
 * named arguments.
 */
internal class MemoizingAppender : AbstractAppender(
    MemoizingAppender::class.simpleName,
    null, // No filtering.
    createDefaultLayout(),
    true, // Propagate exceptions to the app.
    null // No properties.
) {
    private val mutableEvents = arrayListOf<LogEvent>()

    /**
     * All events that have been remembered by this appender.
     */
    val events: List<LogEvent> = mutableEvents

    init {
        start()
    }

    /**
     * Remembers the given [event].
     */
    override fun append(event: LogEvent) {
        mutableEvents.add(event)
    }
}
