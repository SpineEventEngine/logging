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

package given.map

import io.spine.logging.Level
import io.spine.logging.Level.Companion.WARNING
import io.spine.logging.WithLogging

/**
 * A test fixture for stubbing logging operations.
 *
 * Extending classes must provide parameterless constructors because
 * instances of these fixtures are created via Kotlin reflection using
 * a class reference.
 */
public abstract class LoggingTestFixture : WithLogging {

    public fun logAt(
        level: Level,
        message: String = "Stub logging message at `${level.name}`."
    ) {
        logger.at(level).log {
            message
        }
    }
}

@Suppress("MagicNumber")
public object CustomLoggingLevel {
    public val ANNOUNCEMENT: Level = Level("ANNOUNCEMENT", WARNING.value + 50)
}
