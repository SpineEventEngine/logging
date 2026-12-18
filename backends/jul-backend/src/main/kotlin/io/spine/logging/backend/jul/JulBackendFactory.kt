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

package io.spine.logging.backend.jul

import io.spine.logging.backend.BackendFactory
import io.spine.logging.backend.LoggerBackend

/**
 * A [BackendFactory] producing [LoggerBackend] that supports publishing
 * of logging records according to configured [LogLevelMap][io.spine.logging.context.LogLevelMap].
 */
public class JulBackendFactory: BackendFactory() {

    public override fun create(loggingClass: String): LoggerBackend =
        JulBackend(loggerName(loggingClass))

    /**
     * Returns a fully-qualified name of this class.
     */
    override fun toString(): String = javaClass.name
}
