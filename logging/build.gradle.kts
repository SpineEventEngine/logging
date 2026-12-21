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

import io.spine.dependency.kotlinx.DateTime
import io.spine.dependency.kotlinx.AtomicFu
import io.spine.dependency.local.Base
import io.spine.dependency.local.Reflect
import io.spine.gradle.publish.SpinePublishing
import io.spine.gradle.publish.spinePublishing
import io.spine.gradle.testing.registerTestTasks

plugins {
    `kmp-module`
    `kmp-publish`
}

// This module configures `spinePublishing` on its own to change a prefix
// specified by the root project.
spinePublishing {
    artifactPrefix = "spine-"
    destinations = rootProject.the<SpinePublishing>().destinations
    customPublishing = true
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                api(Base.annotations)
                implementation(DateTime.lib)
                implementation(Reflect.lib)
                implementation(AtomicFu.lib)
            }
        }
        getByName("jvmMain") {
            dependencies {
                implementation(DateTime.lib)
                implementation(Reflect.lib)
                implementation(AtomicFu.lib)
                runtimeOnly(project(":jvm-default-platform"))
            }
        }
        getByName("jvmTest") {
            dependencies {
                implementation(project(":probe-backend"))
                implementation(project(":logging-testlib"))
            }
        }
    }
}

tasks.registerTestTasks()
