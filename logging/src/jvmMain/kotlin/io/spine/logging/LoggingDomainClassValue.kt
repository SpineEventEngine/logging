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

import io.spine.logging.LoggingDomain.Companion.noOp
import io.spine.reflect.PackageAnnotationLookup
import kotlin.reflect.KClass
import kotlin.reflect.full.findAnnotation

/**
 * Obtains a [LoggingDomain] for a Java or Kotlin class.
 *
 * The annotation is looked as:
 *   1. An annotation of the type [LoggingDomain] of the given class or
 *      an annotation of enclosing classes from innermost to outermost.
 *   2. The same as 1. but for [JvmLoggingDomain] annotation.
 *   3. As a package annotation (of the type [JvmLoggingDomain]) for the package
 *      of the given class, or "parent" packages from innermost to outermost.
 *
 * When [JvmLoggingDomain] is found, it is converted to a [LoggingDomain] instance.
 */
internal object LoggingDomainClassValue: ClassValue<LoggingDomain>() {

    private val jvmLoggingDomains = PackageAnnotationLookup(JvmLoggingDomain::class.java)

    internal fun get(cls: KClass<*>) = get(cls.java)

    @Suppress("ReturnCount") // to ease the flow on null results
    override fun computeValue(javaClass: Class<*>): LoggingDomain {

        with(javaClass) {
            findWithNesting<LoggingDomain>()?.let {
                return it
            }
            findWithNesting<JvmLoggingDomain>()?.let {
                return it.toLoggingDomain()
            }
        }

        val classPackage = javaClass.`package`
        val jvmLoggingDomain = jvmLoggingDomains.getFor(classPackage)
        val loggingDomain = jvmLoggingDomain?.toLoggingDomain() ?: noOp
        return loggingDomain
    }
}

/**
 * Attempts to find the annotation of type [T] in this [KClass] or enclosing classes.
 */
@Suppress("ReturnCount") // to ease the flow on null results
private inline fun <reified T: Annotation> Class<*>.findWithNesting(): T? {

    // `kotlin.reflect.findAnnotation()` throws an error on an attempt
    // to be called upon a Java anonymous class. Anyway, the domain annotation
    // can't be applied to local members.
    if (!isAnonymousClass) {
        kotlin.findAnnotation<T>()?.let {
            return it
        }
    }

    var enclosingClass = this.enclosingClass
    while (enclosingClass != null) {
        enclosingClass.kotlin.findAnnotation<T>()?.let {
            return it
        }
        enclosingClass = enclosingClass.enclosingClass
    }

    return null
}

/**
 * Converts this [JvmLoggingDomain] instance to a [LoggingDomain] instance.
 */
private fun JvmLoggingDomain.toLoggingDomain(): LoggingDomain = LoggingDomain(value)
