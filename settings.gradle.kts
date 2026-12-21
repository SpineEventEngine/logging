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

pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "logging"

include(
    "logging",
    "logging-testlib",
)

includeBackend(
    "log4j2-backend",
    "jul-backend",
    "probe-backend",
    "otel-backend",
    "otel-backend-bootstrap",
)

includeContext(
    "context-tests",
    "grpc-context",
    "std-context",
)

includePlatform(
    "jvm-default-platform"
)

includeTest(
    "fixtures",
    "jvm-jul-backend-std-context",
    "jvm-jul-backend-grpc-context",
    "jvm-log4j2-backend-std-context",
    "jvm-slf4j-jdk14-backend-std-context",
    "jvm-slf4j-reload4j-backend-std-context",
    "smoke-test",
)

fun includeBackend(vararg modules: String) = includeTo("backends", modules)

fun includeContext(vararg modules: String) = includeTo("contexts", modules)

fun includePlatform(vararg modules: String) = includeTo("platforms", modules)

fun includeTest(vararg modules: String) = includeTo("tests", modules)

fun includeJvm(vararg modules: String) = includeTo("jvm", modules)

fun includeTo(directory: String, modules: Array<out String>) = modules.forEach { name ->
    include(name)
    project(":$name").projectDir = file("$directory/$name")
}
