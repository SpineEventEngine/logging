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

package io.spine.logging.backend.system

import io.spine.logging.backend.Clock
import java.util.concurrent.TimeUnit.MILLISECONDS

/**
 * Default millisecond-precision clock.
 *
 * See class documentation in [Clock] for important implementation restrictions.
 *
 * @see <a href="https://github.com/google/flogger/blob/a57c9b13104be26fa577da9dc089f41d33f5201a/api/src/main/java/com/google/common/flogger/backend/system/SystemClock.java#L26">
 *     Original Java code</a> for historical context.
 */
public class SystemClock private constructor() : Clock() {

    public override fun getCurrentTimeNanos(): Long =
        MILLISECONDS.toNanos(System.currentTimeMillis())

    override fun toString(): String = "Default millisecond precision clock"

    public companion object {
        private val INSTANCE: SystemClock = SystemClock()
        /** Called during logging platform initialization; MUST NOT call any code that might log. */
        @JvmStatic
        public fun getInstance(): SystemClock = INSTANCE
    }
}
