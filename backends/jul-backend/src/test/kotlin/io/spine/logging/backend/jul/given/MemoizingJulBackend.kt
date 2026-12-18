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

import io.spine.logging.backend.jul.AbstractJulBackend
import io.spine.logging.backend.LogData
import java.util.logging.LogRecord
import java.util.logging.Logger

/**
 * An instantiatable [AbstractJulBackend] that remembers the fact
 * of usage of [ForcingLogger].
 */
internal class MemoizingJulBackend(logger: Logger) : AbstractJulBackend(logger) {

    /**
     * Tells whether the last call to [AbstractJulBackend.log]
     * used a forcing logger.
     */
    internal var wasForcingLoggerUsed = false
        private set

    /**
     * This method is not used by [AbstractJulBackend].
     */
    override fun log(data: LogData) {
        // no-op
    }

    /**
     * This class never tries to format anything in [MemoizingLogger.log],
     * so this method is not expected to be ever called.
     */
    override fun handleError(error: RuntimeException, badData: LogData) {
        throw UnsupportedOperationException()
    }

    /**
     * Explicitly creates a forcing child logger.
     *
     * Normally, the forcing logger is obtained from [LogManager][java.util.logging.LogManager].
     * But in tests, the used [MemoizingLogger] is an explicit subclass of [Logger],
     * that is not a part of log manager's hierarchy. So, we have to create
     * an explicit forcing child logger too.
     */
    override fun getForcingLogger(parent: Logger): Logger {
        return ForcingLogger(parent)
    }

    /**
     * An explicit forcing logger that notifies the outer [MemoizingJulBackend]
     * that it was used.
     */
    private inner class ForcingLogger(parent: Logger) :
        Logger(parent.name + ".__forced__", null) {

        init {
            setParent(parent)
        }

        override fun log(record: LogRecord) {
            wasForcingLoggerUsed = true
            super.log(record)
        }
    }
}
