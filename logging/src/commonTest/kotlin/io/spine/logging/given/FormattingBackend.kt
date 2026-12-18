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

package io.spine.logging.given

import io.spine.logging.Level
import io.spine.logging.backend.LogData
import io.spine.logging.backend.LoggerBackend

/**
 * A memoizing backend that captures logged messages.
 */
internal open class FormattingBackend : LoggerBackend() {

    private val mutableLogged = mutableListOf<String>()

    /**
     * The captured messages that have been logged by this backend.
     */
    val logged: List<String> get() = mutableLogged

    override val loggerName: String = "<unused>"

    override fun isLoggable(level: Level): Boolean = true

    /**
     * Logs the literal argument from the given [LogData].
     */
    override fun log(data: LogData) {
        mutableLogged.add("${data.literalArgument}")
    }

    // Do not handle any errors in the backend, so we can test
    // “last resort” error handling.
    override fun handleError(error: RuntimeException, badData: LogData) = throw error
}
