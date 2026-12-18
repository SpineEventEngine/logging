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

package io.spine.logging.backend.log4j2

import io.spine.logging.Level
import io.spine.logging.backend.LogData
import io.spine.logging.backend.LoggerBackend
import org.apache.logging.log4j.core.Logger

/**
 * A logging backend that uses Log4j2 to output log statements.
 */
internal class Log4j2LoggerBackend(private val logger: Logger) : LoggerBackend() {

    override val loggerName: String?
        get() = logger.name

    override fun isLoggable(level: Level): Boolean =
        logger.isEnabled(level.toLog4j())

    override fun log(data: LogData) {
        // The caller must ensure isLoggable() is checked before calling this method.
        logger.get().log(data.toLog4jEvent(logger))
    }

    override fun handleError(error: RuntimeException, badData: LogData) {
        logger.get().log(badData.toLog4jEvent(logger, error))
    }
}
