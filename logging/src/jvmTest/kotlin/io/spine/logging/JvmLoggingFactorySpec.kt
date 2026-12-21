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

import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldNotBeSameInstanceAs
import io.spine.logging.LoggingFactory.loggingDomainOf
import io.spine.logging.backend.probe.captureLogData
import io.spine.logging.given.EnclosingClass
import io.spine.logging.given.EnclosingClassA
import io.spine.logging.given.EnclosingClassB
import io.spine.logging.given.EnclosingCompanionObject
import io.spine.logging.given.EnclosingDataClass
import io.spine.logging.given.EnclosingEnumClass
import io.spine.logging.given.EnclosingObject
import io.spine.logging.given.EnclosingSealedClass
import io.spine.logging.given.SealedInheritingChild
import io.spine.logging.given.SealedOverridingChild
import io.spine.logging.given.domain.AnnotatedClass
import io.spine.logging.given.domain.IndirectlyAnnotatedClass
import io.spine.logging.given.domain.nested.NonAnnotatedNestedPackageClass
import kotlin.reflect.KClass
import kotlin.reflect.jvm.jvmName
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@DisplayName("`JvmLoggingFactory` should")
internal class JvmLoggingFactorySpec {

    @Nested inner class
    `create a logger for the enclosing` {

        @Test
        fun `class`() {
            val logged = captureLogData {
                EnclosingClass().logger.atInfo().log()
            }
            logged shouldHaveSize 1
            logged.first().loggerName shouldBe EnclosingClass::class.qualifiedName
        }

        @Test
        fun `sealed class`() {
            val logged = captureLogData {
                SealedInheritingChild().logger.atInfo().log()
                SealedOverridingChild().logger.atInfo().log()
            }
            logged shouldHaveSize 2
            logged[0].loggerName shouldBe EnclosingSealedClass::class.qualifiedName
            logged[1].loggerName shouldBe SealedOverridingChild::class.qualifiedName
        }

        @Test
        fun `data class`() {
            val logged = captureLogData {
                EnclosingDataClass().logger.atInfo().log()
            }
            logged shouldHaveSize 1
            logged.first().loggerName shouldBe EnclosingDataClass::class.qualifiedName
        }

        @Test
        fun `enum class`() {
            val logged = captureLogData {
                EnclosingEnumClass.ONE.logger.atInfo().log()
                EnclosingEnumClass.TWO.logger.atInfo().log()
                EnclosingEnumClass.THREE.logger.atInfo().log()
            }
            logged shouldHaveSize 3
            logged.map { it.loggerName }.distinct() shouldHaveSize 1
            logged.first().loggerName shouldBe EnclosingEnumClass::class.qualifiedName
        }

        @Test
        fun `local class`() {
            class EnclosingLocalClass {
                val logger = LoggingFactory.forEnclosingClass()
            }

            val logged = captureLogData {
                EnclosingLocalClass().logger.atInfo().log()
            }

            logged shouldHaveSize 1
            // A local class doesn't have a qualified name.
            logged.first().loggerName shouldBe EnclosingLocalClass::class.jvmName
        }

        @Test
        fun `object`() {
            val logged = captureLogData {
                EnclosingObject.logger.atInfo().log()
            }
            logged shouldHaveSize 1
            logged.first().loggerName shouldBe EnclosingObject::class.qualifiedName
        }

        @Test
        fun `companion object`() {
            val logged = captureLogData {
                EnclosingCompanionObject.logger.atInfo().log()
            }
            logged shouldHaveSize 1
            logged.first().loggerName shouldBe EnclosingCompanionObject::class.qualifiedName
        }

        @Test
        fun `anonymous object`() {
            var anonymousClass: KClass<*>? = null // Will be used for assertion.
            val logged = captureLogData {
                val anonymous = object {
                    val logger = LoggingFactory.forEnclosingClass()
                }
                anonymousClass = anonymous::class
                anonymous.logger.atInfo().log()
            }
            logged shouldHaveSize 1
            // An anonymous object doesn't have a qualified name.
            logged.first().loggerName shouldBe anonymousClass!!.jvmName
        }
    }

    @Test
    fun `provide the same logger for the same enclosing class`() {
        val firstLogger = LoggingFactory.forEnclosingClass()
        val secondLogger = LoggingFactory.forEnclosingClass()
        firstLogger shouldBeSameInstanceAs secondLogger
        firstLogger shouldBe secondLogger
    }

    @Test
    fun `provide different loggers for different classes`() {
        val loggerA = EnclosingClassA().logger
        val loggerB = EnclosingClassB().logger
        loggerA shouldNotBeSameInstanceAs loggerB
        loggerA shouldNotBe loggerB
    }

    @Nested inner class
    `obtain a logging domain for` {

        @Test
        fun `directly annotated class`() {
            val loggingDomain = loggingDomainOf(AnnotatedClass::class)
            loggingDomain.name shouldBe "OnClass"
        }

        @Test
        fun `a class with annotated package`() {
            val loggingDomain = loggingDomainOf(IndirectlyAnnotatedClass::class)
            loggingDomain.name shouldBe "OnPackage"
        }

        @Test
        fun `a class in a nested non-annotated package`() {
            val loggingDomain = loggingDomainOf(NonAnnotatedNestedPackageClass::class)
            loggingDomain.name shouldBe "OnPackage"
        }
    }
}
