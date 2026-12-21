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

package io.spine.logging.context.grpc

import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.optional.shouldBePresent
import io.kotest.matchers.types.shouldBeInstanceOf
import io.spine.logging.context.AbstractContextDataProviderSpec
import io.spine.logging.context.ContextDataProvider
import java.util.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [GrpcContextDataProvider].
 *
 * @see <a href="https://rb.gy/hccpy">Original Java code</a> for historical context.
 */
@DisplayName("`GrpcContextDataProvider` should")
internal class GrpcContextDataProviderSpec : AbstractContextDataProviderSpec() {

    override val implementationUnderTest: ContextDataProvider = GrpcContextDataProvider()

    @Test
    fun `load as a Java service`() {
        val contextDataProviderLoader = ServiceLoader.load(ContextDataProvider::class.java)
        val optionalContextDataProvider = contextDataProviderLoader.findFirst()
        optionalContextDataProvider.shouldBePresent()

        val contextDataProvider = optionalContextDataProvider.get()
        contextDataProvider.shouldNotBeNull()
        contextDataProvider.shouldBeInstanceOf<GrpcContextDataProvider>()
    }
}
