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

import io.spine.dependency.lib.AutoService
import io.spine.dependency.lib.AutoServiceKsp
import io.spine.dependency.lib.OpenTelemetryKotlin
import io.spine.gradle.publish.SpinePublishing
import io.spine.gradle.publish.spinePublishing
import io.spine.gradle.testing.registerTestTasks

plugins {
    `kmp-module`
    `kmp-publish`
    ksp
}

// `kmp-module` publications are configured by `kmp-publish` (the `spinePublishing`
// extension does not yet support Kotlin Multiplatform). The artifact is published as
// `spine-logging-otel-backend`, matching the prefix used by the root project.
spinePublishing {
    artifactPrefix = "spine-logging-"
    destinations = rootProject.the<SpinePublishing>().destinations
    customPublishing = true
}

kotlin {
    sourceSets {
        getByName("commonMain") {
            dependencies {
                // The Spine logging backend SPI.
                api(project(":logging"))

                // The OpenTelemetry Kotlin API. Exposed in the public API of
                // `OtelBackendSettings.use(...)`, hence `api` rather than `implementation`.
                api(OpenTelemetryKotlin.api)

                // The no-op `OpenTelemetry` used as the default until an instance is injected.
                implementation(OpenTelemetryKotlin.noop)
            }
        }
        getByName("jvmMain") {
            dependencies {
                // `@AutoService` registers the JVM `BackendFactory` for `ServiceLoader`.
                implementation(AutoService.annotations)
            }
        }
        getByName("jvmTest") {
            dependencies {
                // The native Kotlin OpenTelemetry SDK, used only by tests to build an
                // `OpenTelemetry` instance with a recording log-record processor.
                implementation(OpenTelemetryKotlin.core)
                implementation(OpenTelemetryKotlin.implementation)

                implementation(project(":logging-testlib"))

                // Provides `DefaultPlatform`, which discovers the `@AutoService` factory,
                // so the full Spine → backend path can be exercised end-to-end.
                runtimeOnly(project(":jvm-default-platform"))
            }
        }
    }
}

dependencies {
    // KSP generates the `META-INF/services` registration from `@AutoService` on the
    // JVM target. In a KMP module the configuration is target-suffixed (`kspJvm`).
    add("kspJvm", AutoServiceKsp.processor)
}

// Registers the `fastTest`/`slowTest` tasks and the `*Spec`/`*Test` filter,
// matching the core `logging` module.
tasks.registerTestTasks()
