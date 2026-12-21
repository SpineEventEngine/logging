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

import io.spine.logging.LoggingFactory.loggerFor

/**
 * Provides a [Logger] instance as a property.
 *
 * Implement this interface when logging is needed.
 *
 * Usage example:
 *
 * ```kotlin
 * class MyClass : WithLogging {
 *     fun doAction() {
 *         logger.atInfo().log { "Action is in progress." }
 *
 *         // Or, via the level shortcut property:
 *
 *         atInfo.log { "Action is in progress." }
 *     }
 * }
 * ```
 */
public interface WithLogging {

    /**
     * Returns the logger created for this class.
     */
    public val logger: Logger
        get() = loggerFor(this::class)

    /**
     * Convenience method for obtaining the logger created for this class
     * when calling from Java code, avoiding the `get` prefix.
     */
    public fun logger(): Logger = logger

    /**
     * The shortcut for `logger.atError()`.
     */
    public val atError: Logger.Api get() = logger.atError()

    /**
     * The shortcut for `logger.atSevere()`.
     */
    public val atSevere: Logger.Api get() = logger.atSevere()

    /**
     * The shortcut for `logger.atWarning()`.
     */
    public val atWarning: Logger.Api get() = logger.atWarning()

    /**
     * The shortcut for `logger.atInfo()`.
     */
    public val atInfo: Logger.Api get() = logger.atInfo()

    /**
     * The shortcut for `logger.atConfig()`.
     */
    public val atConfig: Logger.Api get() = logger.atConfig()

    /**
     * The shortcut for `logger.atDebug()`.
     */
    public val atDebug: Logger.Api get() = logger.atDebug()

    /**
     * The shortcut for `logger.atFine()`.
     */
    public val atFine: Logger.Api get() = logger.atFine()

    /**
     * The shortcut for `logger.atFiner()`.
     */
    public val atFiner: Logger.Api get() = logger.atFiner()

    /**
     * The shortcut for `logger.atTrace()`.
     */
    public val atTrace: Logger.Api get() = logger.atTrace()

    /**
     * The shortcut for `logger.atFinest()`.
     */
    public val atFinest: Logger.Api get() = logger.atFinest()
}
