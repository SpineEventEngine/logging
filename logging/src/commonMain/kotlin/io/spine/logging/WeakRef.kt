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

/**
 * A weak reference holder that manages references that can be garbage collected.
 *
 * This class provides platform-specific implementation of weak references,
 * which allow objects to be garbage collected when they are no longer strongly
 * referenced elsewhere in the application.
 *
 * @param T The type of the referenced object.
 * @property referent The object to be weakly referenced.
 */
internal expect class WeakRef<T : Any>(referent: T) {

    /**
     * Returns the referent object, or `null` if it has been garbage collected.
     */
    fun get(): T?
}
