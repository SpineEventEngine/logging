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
import io.spine.logging.given.domain.AnnotatedClass
import io.spine.logging.given.domain.IndirectlyAnnotatedClass
import io.spine.logging.given.domain.nested.NonAnnotatedNestedPackageClass
import kotlin.reflect.KClass
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`LoggingDomainClassValue` should")
class LoggingDomainClassValueSpec {

    private fun lDomainOf(cls: KClass<*>) = LoggingDomainClassValue.get(cls)

    @Test
    fun `obtain a domain from an annotated Kotlin class`() {
        lDomainOf(DirectlyAnnotated::class).name shouldBe "Direct"
    }

    @Test
    fun `obtain noOp domain from a not annotated class which does not have annotated package`() {
        lDomainOf(NotAnnotated::class) shouldBeSameInstanceAs LoggingDomain.noOp
    }

    @Test
    fun `obtain a domain from 'JvmLoggingDomain' annotation of a class`() {
        lDomainOf(AnnotatedClass::class).name shouldBe "OnClass"
    }

    @Test
    fun `obtain a domain from 'JvmLoggingDomain' annotation of a direct package`() {
        lDomainOf(IndirectlyAnnotatedClass::class).name shouldBe "OnPackage"
    }

    @Test
    fun `obtain a domain from 'JvmLoggingDomain' annotation of an upper package`() {
        lDomainOf(NonAnnotatedNestedPackageClass::class).name shouldBe "OnPackage"
    }

    @Test
    fun `obtain a domain from a nested inner class`() {
        lDomainOf(
            OuterAnnotated.NonAnnotated.InterimAnnotated.DeepestNonAnnotated::class
        ).name shouldBe "Interim"
    }

    @Test
    fun `obtain a domain from a nested not inner class`() {
        lDomainOf(
            OuterAnnotated.NonAnnotated.NonInnerNonAnnotated::class
        ).name shouldBe "Outer"
    }
}

@LoggingDomain("Direct")
private class DirectlyAnnotated

private class NotAnnotated

@LoggingDomain("Outer")
private class OuterAnnotated {

    class NonAnnotated {

        @LoggingDomain("Interim")
        inner class InterimAnnotated {
            inner class DeepestNonAnnotated
        }

        class NonInnerNonAnnotated
    }
}
