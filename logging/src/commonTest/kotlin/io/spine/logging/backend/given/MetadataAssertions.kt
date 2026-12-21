/*
 * Copyright 2023, The Flogger Authors.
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

package io.spine.logging.backend.given

import io.spine.logging.backend.Metadata
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.ints.shouldBeExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.spine.logging.MetadataKey

/**
 * This file contains Kotest-like assertions for [Metadata].
 *
 * They are needed because [Metadata] doesn't extend [Collection] itself,
 * or any of its inheritors.
 */
@Suppress("unused") // It is used for file-level docs.
private val about = ""

/**
 * Asserts that this [Metadata] doesn't have any key/value pairs.
 */
internal fun Metadata.shouldBeEmpty() {
    size() shouldBeExactly 0
}

/**
 * Asserts that this [Metadata] has the given [number] of key/value pairs.
 */
internal infix fun Metadata.shouldHaveSize(number: Int) {
    size() shouldBeExactly number
}

/**
 * Asserts that this [Metadata] has a [key] with the mapped [values].
 */
internal fun <T : Any> Metadata.shouldContainInOrder(key: MetadataKey<T>, vararg values: T) {
    valuesOf(key) shouldContainInOrder values.asList()
}

/**
 * Asserts that this [Metadata] has a [key] with the given [value].
 *
 * The given [value] should be the first one, which was mapped to the [key].
 */
internal fun <T : Any> Metadata.shouldHaveFirstValue(key: MetadataKey<T>, value: T) {
    findValue(key) shouldBe value
}

/**
 * Asserts that this [Metadata] does NOT HAVE a value for the given [key].
 */
internal infix fun <T : Any> Metadata.shouldNotContain(key: MetadataKey<T>) {
    findValue(key).shouldBeNull()
}

/**
 * Asserts that this [Metadata] has one or more values for the given [key].
 */
internal infix fun <T : Any> Metadata.shouldContain(key: MetadataKey<T>) {
    findValue(key).shouldNotBeNull()
}

/**
 * Asserts that this [Metadata] has a [key] to which only a single [value] is mapped.
 */
internal fun <T : Any> Metadata.shouldUniquelyContain(key: MetadataKey<T>, value: T) {
    findValue(key) shouldBe value
    @Suppress("UNCHECKED_CAST") val allKeys: List<MetadataKey<T>> =
        (0..<size()).map { i -> (getKey(i) as MetadataKey<T>) }.toList()
    allKeys.indexOf(key) shouldBe allKeys.lastIndexOf(key)
}

private fun <T : Any> Metadata.valuesOf(key: MetadataKey<T>): List<T> {
    val values: MutableList<T> = ArrayList()
    for (n in 0..<size()) {
        if (getKey(n) == key) {
            values.add(key.cast(getValue(n))!!)
        }
    }
    return values
}
