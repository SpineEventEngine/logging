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

import io.spine.annotation.VisibleForTesting
import io.spine.logging.Level
import io.spine.logging.Level.Companion.SEVERE
import io.spine.logging.backend.LoggerBackend
import io.spine.logging.toJavaLogging
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * An abstract implementation of `java.util.logging` (JUL) based backend.
 *
 * This class handles everything except formatting of a log message and metadata.
 *
 * @see <a href="https://rb.gy/jzz7x">Original Java code</a> for historical context.
 */
public abstract class AbstractJulBackend : LoggerBackend {

    private val logger: Logger

    /**
     * Creates an abstract backend for the given [Logger].
     */
    internal constructor(logger: Logger) {
        this.logger = logger
    }

    /**
     * Constructs an abstract backend for the logger named [loggingClass].
     *
     * The name is used as given: callers pass a logger name already derived from the
     * logging class through the shared `BackendFactory.loggerName` convention
     * (`$` replaced by `.`).
     */
    protected constructor(loggingClass: String) : this(
        Logger.getLogger(loggingClass)
    )

    public override val loggerName: String?
        get() = logger.name

    public override fun isLoggable(level: Level): Boolean = logger.isLoggable(level.toJavaLogging())

    /**
     * Logs the given record using this backend. If [wasForced] is set, the backend will make a
     * best-effort attempt to bypass any log level restrictions in the underlying Java [Logger],
     * but there are circumstances in which this can fail.
     */
    public fun log(record: LogRecord, wasForced: Boolean) {
        // Do the fast boolean check (which normally succeeds) before calling isLoggable().
        if (!wasForced || logger.isLoggable(record.level)) {
            logger.log(record)
        } else {
            // In all cases we still call the filter (if one exists)
            // even though we ignore the result.
            // Use a local variable to avoid race conditions
            // where the filter can be unset at any time.
            val filter = logger.filter
            filter?.isLoggable(record)
            if (logger.javaClass == Logger::class.java || cannotUseForcingLogger) {
                publish(logger, record)
            } else {
                forceLoggingViaChildLogger(record)
            }
        }
    }

    private fun publish(logger: Logger, record: LogRecord) {
        for (handler in logger.handlers) {
            handler.publish(record)
        }
        if (logger.useParentHandlers) {
            val parent = logger.parent
            if (parent != null) {
                publish(parent, record)
            }
        }
    }

    /**
     * Forces logging via a child logger, bypassing the parent handlers.
     *
     * WARNING: This code will fail for anonymous loggers `(getName() == null)` and
     * when/if the Logging library supports anonymous loggers, it must ensure that
     * this code path is avoided by not allowing subclasses of `Logger` to be used.
     */
    internal fun forceLoggingViaChildLogger(record: LogRecord) {
        val forcingLogger = getForcingLogger(logger)
        try {
            forcingLogger.level = Level.ALL.toJavaLogging()
        } catch (_: SecurityException) {
            cannotUseForcingLogger = true
            Logger.getLogger("").log(
                SEVERE.toJavaLogging(),
                """
                Forcing log statements has been partially disabled.
                The Logging library cannot modify logger log levels, which is necessary to
                force log statements. This is likely due to an installed `SecurityManager`.
                Forced log statements will still be published directly to log handlers, but
                will not be visible to the `log(LogRecord)` method of `Logger` subclasses.
                """.trimIndent()
            )
            publish(logger, record)
            return
        }
        forcingLogger.log(record)
    }

    @VisibleForTesting
    internal open fun getForcingLogger(parent: Logger): Logger =
        Logger.getLogger(parent.name + ".__forced__")

    public companion object {
        @Volatile
        private var cannotUseForcingLogger: Boolean = false
    }
}
