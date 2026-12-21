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

package io.spine.logging.backend

/**
 * Loads `io.spine.logging.backend.system.DefaultPlatform` by its class name.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/backend/Platform.java">
 *   Original Java code</a> for historical context.
 */
internal actual fun loadPlatform(): Platform {

    /**
     * The first available platform from this list is used.
     *
     * Each platform is defined separately outside of this array
     * so that the `IdentifierNameString` annotation can be applied to each.
     * This annotation tells Proguard that these strings refer to class names.
     * If Proguard decides to obfuscate those classes, it will also obfuscate
     * these strings so that reflection can still be used.
     */
    val availablePlatforms: Array<String> = arrayOf(
        // The fallback/default platform gives a workable, logging backend.
        "io.spine.logging.backend.system.DefaultPlatform"
    )

    val platform: Platform = loadFirstAvailablePlatform(availablePlatforms)
    return platform
}

@Suppress("TooGenericExceptionCaught", "InstanceOfCheckForException")
private fun loadFirstAvailablePlatform(platformClass: Array<String>): Platform {
    val errorMessage = StringBuilder()
    // Try the reflection-based approach as a backup, if the provider isn't available.
    for (clazz in platformClass) {
        try {
            return Class.forName(clazz)
                .getConstructor()
                .newInstance() as Platform
        } catch (e: Throwable) {
            // Catch errors so if we can't find _any_ implementations,
            // we can report something useful.
            // Unwrap any generic wrapper exceptions for readability here
            // (extend this as needed).
            val th = if (e::class.simpleName!!.contains("InvocationTargetException")) {
                e.cause
            } else {
                e
            }
            errorMessage.append('\n')
                .append(clazz)
                .append(": ")
                .append(th)
        }
    }
    error(errorMessage.insert(0, "No logging platforms found:").toString())
}
