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

package io.spine.logging.context

import java.io.Serial

/**
 * Thrown if it can be determined that contexts have been closed incorrectly.
 *
 * Note that the point at which this exception is thrown may not itself be
 * the point where the mishandling occurred, but simply where it was first detected.
 */
public class InvalidLoggingContextStateException(message: String, cause: Throwable) :
    IllegalStateException(message, cause) {
    private companion object {
        @Serial
        private const val serialVersionUID = 0L
    }
}
