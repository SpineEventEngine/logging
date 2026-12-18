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

package io.spine.logging.backend.probe

import io.spine.logging.backend.LoggerBackend

/**
 * A typed [BackendFactory][io.spine.logging.backend.BackendFactory].
 *
 * This interface can't extend the original factory because it is an abstract class.
 *
 * Knowing a type of the returned backend is useful when it is used in a pair with
 * [DynamicBackendFactory] to perform test assertions. With a captured type,
 * we do not lose the API of stub backends. For example, allowing us to retrieve
 * the remembered log data from `FakeLoggerBackend`.
 *
 * The type is public because it is used in a public inline method.
 *
 * @param T type of the returned backends.
 */
public fun interface TypedBackendFactory<out T : LoggerBackend> {

    /**
     * Creates a logger backend for the given class name.
     */
    public fun create(loggingClassName: String): T
}
