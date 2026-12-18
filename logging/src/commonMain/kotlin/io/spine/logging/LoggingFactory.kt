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

import kotlin.reflect.KClass

/**
 * A factory for logging objects.
 */
@Suppress("unused") // parameters are used in actual classes, but not here.
public expect object LoggingFactory {

    /**
     * Obtains the logger for the enclosing class.
     *
     * The implementation should return the same logger instance for the same class.
     */
    public fun forEnclosingClass(): Logger

    /**
     * Obtains the logger for the given class.
     *
     * The implementation should return the same logger instance for the same class.
     */
    public fun loggerFor(cls: KClass<*>): Logger

    /**
     * Obtains a logging domain for the given class.
     *
     * If the domain is not specified, returns [LoggingDomain.noOp].
     */
    public fun loggingDomainOf(cls: KClass<*>): LoggingDomain

    /**
     * Creates a key for a single piece of metadata. If metadata is set more than once
     * with this key for the same log statement, only the last value is used and
     * other values are ignored (although callers should never rely on this behavior).
     *
     * Key instances behave like singletons, and two key instances with the same label will still
     * be considered distinct. The recommended approach is to always assign [MetadataKey]
     * instances to static final constants.
     *
     * @param T the type of the value associated with this key.
     */
    public fun <T: Any> singleMetadataKey(label: String, valueClass: KClass<T>): MetadataKey<T>

    /**
     * Creates a key for a repeated piece of metadata. If metadata is added more than once
     * with this key for a log statement, all values are retained as key/value pairs in
     * the order they were added.
     *
     * Key instances behave like singletons, and two key instances with the same label will still
     * be considered distinct. The recommended approach is to always assign [MetadataKey]
     * instances to static final constants.
     *
     * @param T the type of the value associated with this key.
     */
    public fun <T: Any> repeatedMetadataKey(label: String, valueClass: KClass<T>): MetadataKey<T>
}

/**
 * Obtains a name of a logger to be used for this class.
 *
 * For a fully qualified class, its name will be used.
 * Otherwise, if a class has a simple name, it will be used.
 * If a class does not have a simple name, the string representation
 * of the class will be returned.
 */
internal fun KClass<*>.toLoggerName(): String = qualifiedName?:simpleName?:toString()
