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

import io.spine.logging.backend.BackendFactory
import io.spine.logging.backend.LoggerBackend
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.Logger

/**
 * Backend factory for Log4j2.
 *
 * When using `io.spine.logging.backend.system.DefaultPlatform`, this factory will
 * automatically be used if it is included on the classpath, and no other implementation
 * of `BackendFactory` (other than the default implementation) is present.
 *
 * To specify it more explicitly or to work around an issue where multiple backend implementations
 * are on the classpath, you can set `spine.logging.backend_factory` system property to
 * `io.spine.logging.backend.log4j2.Log4j2BackendFactory`.
 */
public class Log4j2BackendFactory : BackendFactory() {

    override fun create(loggingClass: String): LoggerBackend {
        val name = loggerName(loggingClass)

        // There is log4j.Logger interface and log4j.core.Logger implementation.
        // Implementation exposes more methods that are needed by the backend.
        // So, we have to cast an interface back to its implementation.
        val logger = LogManager.getLogger(name) as Logger

        return Log4j2LoggerBackend(logger)
    }

    /** Returns a fully-qualified name of this class. */
    override fun toString(): String = javaClass.name
}
