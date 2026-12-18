/*
 * Copyright 2023, The Flogger Authors.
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

package io.spine.logging.backend.jul

import io.spine.logging.LogContext
import io.spine.logging.backend.LogData
import io.spine.logging.backend.Metadata
import java.io.Serial

/**
 * An eagerly evaluating JUL [java.util.logging.LogRecord] that can be passed to a normal handler.
 */
public class JulRecord : AbstractJulRecord {

    public companion object {

        @Serial
        private const val serialVersionUID: Long = 0L

        /** Creates a [JulRecord] for a normal log statement from the given data. */
        @JvmStatic
        public fun create(data: LogData, scope: Metadata): JulRecord = JulRecord(data, scope)

        /**
         * Deprecated. Use [create] and pass scoped metadata in.
         */
        @Deprecated("Use create(LogData, Metadata)")
        @JvmStatic
        public fun create(data: LogData): JulRecord = create(data, Metadata.empty())

        /** Creates a [JulRecord] in the case of an error during logging. */
        @JvmStatic
        public fun error(error: RuntimeException, data: LogData, scope: Metadata): JulRecord =
            JulRecord(error, data, scope)

        /**
         * Deprecated. Use [error] and pass scoped metadata in.
         */
        @Deprecated("Use error(RuntimeException, LogData, Metadata)")
        @JvmStatic
        public fun error(error: RuntimeException, data: LogData): JulRecord =
            error(error, data, Metadata.empty())
    }

    private constructor(data: LogData, scope: Metadata): super(data, scope) {
        thrown = getMetadataProcessor().getSingleValue(LogContext.Key.LOG_CAUSE)
        // Force message formatting early to avoid deadlocks in some JUL handlers.
        @Suppress("UNUSED_VARIABLE", "unused")
        val unused = message
    }

    private constructor(error: RuntimeException, data: LogData, scope: Metadata) : super(
        error,
        data,
        scope
    )
}
