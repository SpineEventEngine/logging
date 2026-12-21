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

package io.spine.logging

import io.spine.logging.backend.Platform
import kotlin.reflect.KClass

/**
 * Determines log sites for the current line of code using
 * [LogCallerFinder][io.spine.logging.backend.LogCallerFinder]
 * obtained from a [io.spine.logging.backend.Platform].
 */
public object LogSiteLookup {

    /**
     * Returns a [LogSite] for the caller of the specified class.
     *
     * If log site determination is unsupported, this method returns
     * the [LogSite.Invalid] instance.
     */
    public fun callerOf(loggingApi: KClass<*>): LogSite =
        Platform.getCallerFinder().findLogSite(loggingApi, 0)

    /**
     * Returns a [LogSite] for the current line of code.
     *
     * If log site determination is unsupported, this method returns
     * the [LogSite.Invalid] instance.
     */
    public fun logSite(): LogSite =
        Platform.getCallerFinder().findLogSite(LogSiteLookup::class, 0)
}
