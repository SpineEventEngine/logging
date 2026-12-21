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

package io.spine.logging.given

import io.spine.logging.backend.LogData
import io.kotest.matchers.shouldBe
import io.spine.logging.InjectedLogSite
import io.spine.logging.LogSite
import io.spine.logging.injectedLogSite
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Creates a new [Iterator] over the given [values].
 */
internal fun <T> iterate(vararg values: T): Iterator<T> = listOf(*values).iterator()

/**
 * Asserts that this [LogData] has a given [value] as a literal message.
 */
internal infix fun LogData.shouldHaveMessage(value: String?) {
    literalArgument shouldBe value
}

/**
 * Generates a random [LogSite].
 *
 * All returned sites will have the same class, but different method names
 * and line numbers.
 */
@OptIn(ExperimentalUuidApi::class)
internal fun randomLogSite(): LogSite {
    val randomLine = (1..700).random()
    return injectedLogSite(
        internalClassName = InjectedLogSite::class.qualifiedName!!.replace(".", "/"),
        methodName = "callMe_$randomLine",
        encodedLineNumber = randomLine,
        sourceFileName = Uuid.random().toString(),
    )
}
