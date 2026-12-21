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

package io.spine.logging.backend.log4j2

import io.spine.logging.backend.BackendFactory
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.types.shouldBeInstanceOf
import java.util.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [Log4j2BackendFactory].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/log4j2/src/test/java/com/google/common/flogger/backend/log4j2/Log4j2BackendFactoryTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`Log4j2BackendFactory` should")
internal class Log4j2BackendFactorySpec {

    @Test
    fun `be loaded as a Java service`() {
        val serviceLoader = ServiceLoader.load(BackendFactory::class.java)
        val loadedServices = serviceLoader.toList()
        loadedServices shouldHaveSize 1

        val factory = loadedServices.first()
        factory.shouldNotBeNull()
        factory.shouldBeInstanceOf<Log4j2BackendFactory>()
    }
}
