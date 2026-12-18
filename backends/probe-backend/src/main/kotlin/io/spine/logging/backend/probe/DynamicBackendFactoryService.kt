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

import com.google.auto.service.AutoService
import io.spine.logging.backend.LoggerBackend
import io.spine.logging.backend.BackendFactory

/**
 * Adapts [DynamicBackendFactory] to be used with Java's
 * [ServiceLoader][java.util.ServiceLoader].
 *
 * Each service should have a public no-args constructor to be used
 * by the loader. Which is not the case for object declarations, as they
 * do not have any constructors at all.
 *
 * Until [KT-25892](https://youtrack.jetbrains.com/issue/KT-25892/Allow-objects-to-be-loaded-via-ServiceLoader-or-similar-API)
 * is implemented, we need an adapter for object services.
 *
 * An explicit delegation can't be applied here because [BackendFactory] is a class.
 * Thus, the following snippet fails to compile:
 *
 * ```
 * @AutoService(BackendFactory::class)
 * class DynamicBackendFactoryService : BackendFactory() by DynamicBackendFactory
 * ```
 */
@AutoService(BackendFactory::class)
public class DynamicBackendFactoryService : BackendFactory() {

    /**
     * Delegates actual backend creation to the [DynamicBackendFactory] object.
     */
    override fun create(loggingClass: String): LoggerBackend =
        DynamicBackendFactory.create(loggingClass)

    /**
     * Returns a fully-qualified name of this class.
     */
    override fun toString(): String = javaClass.name
}
