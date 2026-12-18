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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`LoggerFactory` should")
internal class LoggerFactorySpec {

    @Test
    fun `provide the same instance of 'Logger' for the same class`() {
        LoggingFactory.loggerFor(this::class) shouldBeSameInstanceAs
                LoggingFactory.loggerFor(this::class)
    }

    @Test
    fun `give no-op instance for non-annotated classes`() {
        LoggingFactory.loggingDomainOf(String::class) shouldBeSameInstanceAs LoggingDomain.noOp
    }

    @Test
    fun `obtain the domain from an annotated class`() {
        LoggingFactory.loggingDomainOf(ClassWithLoggingDomain::class).name shouldBe "Annota"
    }
}

@LoggingDomain(name = "Annota")
private class ClassWithLoggingDomain: WithLogging
