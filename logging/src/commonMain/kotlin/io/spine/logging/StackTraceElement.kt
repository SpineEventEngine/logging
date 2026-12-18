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
 * Platform-neutral representation of a stack trace element.
 */
public expect class StackTraceElement

/**
 * Creates a stack trace array with [io.spine.logging.StackTraceElement] for the given arguments.
 *
 * @param target The class to get the stack from.
 * @param maxDepth The maximum size of the returned stack (pass -1 for the complete stack).
 * @param skip The minimum number of stack frames to skip before looking for callers.
 */
public expect fun stackForCallerOf(
    target: KClass<*>,
    maxDepth: Int,
    skip: Int
): Array<StackTraceElement>
