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

import io.spine.logging.backend.Platform
import io.spine.reflect.CallerFinder
import kotlin.reflect.KClass

/**
 * Obtains a [Logger] for a given class.
 */
public actual object LoggingFactory {

    /**
     * Associates a [Logger] with a Java class.
     */
    public object LoggerClassValue : ClassValue<Logger>() {
        override fun computeValue(cls: Class<*>): Logger =
            createForClass(cls)
    }

    @JvmStatic
    @JvmName("getLogger") // Set the name explicitly to avoid the synthetic `$logging` suffix.
    public actual fun loggerFor(cls: KClass<*>): Logger {
        val result = LoggerClassValue.get(cls.java)
        return result
    }

    @JvmStatic
    public actual fun loggingDomainOf(cls: KClass<*>): LoggingDomain =
        LoggingDomainClassValue.get(cls)

    @JvmStatic
    public actual fun <T : Any> singleMetadataKey(
        label: String,
        valueClass: KClass<T>
    ): MetadataKey<T> = MetadataKey.single(label, valueClass)

    @JvmStatic
    public fun <T : Any> singleMetadataKey(label: String, valueClass: Class<T>): MetadataKey<T> =
        singleMetadataKey(label, valueClass.kotlin)

    @JvmStatic
    public actual fun <T : Any> repeatedMetadataKey(
        label: String,
        valueClass: KClass<T>
    ): MetadataKey<T> = MetadataKey.repeated(label, valueClass)

    @JvmStatic
    public fun <T : Any> repeatedMetadataKey(label: String, valueClass: Class<T>): MetadataKey<T> =
        repeatedMetadataKey(label, valueClass.kotlin)

    private fun createForClass(cls: Class<*>): Logger {
        val loggerBackend = Platform.getBackend(cls.name)
        return Logger(cls.kotlin, loggerBackend)
    }

    @JvmStatic
    public actual fun forEnclosingClass(): Logger {
        val factoryClass = LoggingFactory::class.java
        val callerStackElement = CallerFinder.findCallerOf(factoryClass, 0)
        val callerClassName = callerStackElement!!.className
        val callerClass = Class.forName(callerClassName)
        val result = LoggerClassValue.get(callerClass)
        return result
    }
}
