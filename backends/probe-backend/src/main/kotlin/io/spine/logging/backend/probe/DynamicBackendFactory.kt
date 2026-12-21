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
import io.spine.logging.backend.BackendFactory
import io.spine.logging.backend.jul.JulBackendFactory

/**
 * A factory that delegates backends creation to another factory
 * and allows changing of the underlying factory at runtime.
 *
 * In general, the logging facade doesn't provide a mechanism for changing
 * the underlying backend factory at runtime. It shouldn't make any sense
 * in real code. But for tests, it can be handy.
 *
 * Different tests may need different backend stubs to perform their assertions.
 * More importantly, they need those stubs [typed][TypedBackendFactory] to access
 * their “enriched” API.
 *
 * This factory uses [JulBackendFactory] as a fall-back option,
 * when no custom [delegate] is specified.
 *
 * The type is public because it is used in a public inline method.
 */
public object DynamicBackendFactory : BackendFactory() {

    private val julBackends = JulBackendFactory()
    private var delegate: TypedBackendFactory<*>? = null

    /**
     * Makes the factory delegate backends creation to the given [factory].
     */
    public fun delegate(factory: TypedBackendFactory<*>) {
        delegate = factory
    }

    /**
     * Resets the custom delegate, and makes the factory delegate
     * backends creation to the default [JulBackendFactory].
     */
    public fun reset() {
        delegate = null
    }

    /**
     * Creates a new backend using the configured [delegate], if any.
     *
     * Otherwise, uses [JulBackendFactory] to create a backend.
     */
    override fun create(loggingClass: String): LoggerBackend =
        delegate?.create(loggingClass) ?: julBackends.create(loggingClass)

    /**
     * Returns a fully qualified name of this class.
     */
    override fun toString(): String = javaClass.name
}
