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

import io.spine.dependency.build.Dokka
import io.spine.dependency.kotlinx.AtomicFu
import io.spine.dependency.kotlinx.Coroutines
import io.spine.dependency.kotlinx.DateTime
import io.spine.dependency.lib.Jackson
import io.spine.dependency.lib.Kotlin
import io.spine.dependency.local.Base
import io.spine.dependency.local.Logging
import io.spine.dependency.local.Validation
import io.spine.dependency.test.JUnit
import io.spine.gradle.publish.PublishingRepos
import io.spine.gradle.publish.spinePublishing
import io.spine.gradle.repo.standardToSpineSdk
import io.spine.gradle.report.coverage.JacocoConfig
import io.spine.gradle.report.license.LicenseReporter
import io.spine.gradle.report.pom.PomGenerator

plugins {
    id("org.jetbrains.dokka")
    idea
    jacoco
    `gradle-doctor`
    `project-report`
}

apply(from = "$rootDir/version.gradle.kts")

spinePublishing {
    artifactPrefix = "spine-logging-"
    toolArtifactPrefix = "NONE"
    modules = setOf(
        "log4j2-backend",
        "jul-backend",
        "otel-backend-bootstrap",
        "std-context",
        "grpc-context",
        "smoke-test",
        "jvm-default-platform",
    )
    destinations = with(PublishingRepos) {
        setOf(
            cloudArtifactRegistry,
            gitHub("logging")
        )
    }
}

allprojects {
    apply(plugin = Dokka.GradlePlugin.id)
    group = "io.spine"
    version = rootProject.extra["versionToPublish"]!!
    repositories.standardToSpineSdk()
    configurations {
        forceVersions()
        all {
            resolutionStrategy {
                force(
                    Kotlin.bom,
                    Coroutines.bom,
                    // Not in `Coroutines.modules`; requested at 1.10.2 by
                    // Ktor 3.4.2 via `opentelemetry-kotlin` in the OTel
                    // backend tests.
                    "${Coroutines.group}:${Coroutines.infix}-slf4j:${Coroutines.version}",
                    AtomicFu.lib,
                    DateTime.lib,
                    Jackson.bom,
                    JUnit.bom,
                    Dokka.BasePlugin.lib,
                    Base.lib,
                    Base.annotations,
                    Logging.lib,
                    Validation.runtime,
                )
            }
        }
    }
}

gradle.projectsEvaluated {
    JacocoConfig.applyTo(project)
    LicenseReporter.mergeAllReports(project)
    PomGenerator.applyTo(project)
}

dependencies {
    productionModules.forEach {
        dokka(project(it.path))
    }
}
