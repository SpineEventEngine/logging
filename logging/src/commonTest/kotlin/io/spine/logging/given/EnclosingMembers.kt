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

import io.spine.logging.Logger
import io.spine.logging.LoggingFactory

/**
 * This file contains different class and object declarations
 * for which a logging factory can provide a logger.
 *
 * @see [LoggingFactory.forEnclosingClass]
 */

internal class EnclosingClass {
    val logger = LoggingFactory.forEnclosingClass()
}

internal class EnclosingClassA {
    val logger = LoggingFactory.forEnclosingClass()
}

internal class EnclosingClassB {
    val logger = LoggingFactory.forEnclosingClass()
}

internal sealed class EnclosingSealedClass {
    open val logger = LoggingFactory.forEnclosingClass()
}

internal class SealedInheritingChild : EnclosingSealedClass()

internal class SealedOverridingChild : EnclosingSealedClass() {
    override val logger = LoggingFactory.forEnclosingClass()
}

internal data class EnclosingDataClass(
    val logger: Logger = LoggingFactory.forEnclosingClass()
)

@Suppress("unused")
internal enum class EnclosingEnumClass {

    ONE, TWO, THREE;

    val logger = LoggingFactory.forEnclosingClass()
}

internal object EnclosingObject {
    val logger = LoggingFactory.forEnclosingClass()
}

internal class EnclosingCompanionObject {
    companion object {
        val logger = LoggingFactory.forEnclosingClass()
    }
}
