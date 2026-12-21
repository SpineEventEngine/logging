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

package io.spine.logging.context

import io.spine.logging.LoggingScope

/**
 * Lightweight internal helper class for context implementations to manage a list of scopes.
 */
public class ScopeItem(
    private val key: ScopeType,
    private val scope: LoggingScope,
    private val next: ScopeItem?
) {
    public companion object {

        /**
         * Adds a new scope to the list for the given type.
         *
         * If the given type is null, or a scope for the type already exists in the list,
         * the original (potentially `null`) list reference is returned.
         */
        @JvmStatic
        public fun addScope(list: ScopeItem?, type: ScopeType?): ScopeItem? {
            return if (type != null && lookup(list, type) == null) {
                ScopeItem(type, type.newScope(), list)
            } else {
                list
            }
        }

        /**
         * Finds a scope instance for the given type in a possibly null scope list.
         */
        @JvmStatic
        public fun lookup(list: ScopeItem?, type: ScopeType): LoggingScope? {
            var currentList = list
            while (currentList != null) {
                if (type == currentList.key) {
                    return currentList.scope
                }
                currentList = currentList.next
            }
            return null
        }
    }
}
