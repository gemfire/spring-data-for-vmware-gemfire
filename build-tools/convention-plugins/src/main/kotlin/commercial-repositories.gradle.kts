/*
 * Copyright 2024 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */

import java.nio.file.Path

plugins {
  id("java-library")
  id("idea")
  id("eclipse")
}

repositories {
  mavenCentral()
  val repositoryConfigFilePath = providers.gradleProperty("spring.gemfire.repositories").getOrElse(
    providers.environmentVariable("HOME").get() + "/.gradle/gradleRepositories.json"
  )
  val jsonString = File(repositoryConfigFilePath).readText(Charsets.UTF_8)
  val repositories = groovy.json.JsonSlurper().parseText(jsonString) as Map<*, *>
  (repositories["repositories"] as List<*>).filterNotNull().map { entry -> entry as Map<*, *> }
    .forEach { entry ->
      val configureRepository: MavenArtifactRepository.() -> Unit = {
        url = uri(entry["url"]!! as String)
        if (!entry["username"]?.toString().isNullOrBlank()) {
          credentials {
            username = entry["username"] as String
            password = entry["password"] as String
          }
        }
      }
      if (entry["private"] == true) {
        // Private repositories may only serve GemFire artifacts, and GemFire artifacts may only
        // come from them. Everything else (Spring, Shiro, ...) must resolve from public repositories.
        exclusiveContent {
          forRepository { maven(configureRepository) }
          filter { includeGroupAndSubgroups("com.vmware.gemfire") }
        }
      } else {
        maven(configureRepository)
      }
    }
}

fun getEtcDirectoryFromProjectPath(path: Path): String {
  var originalPath = path
  for (depth in 0..10) {
    if (originalPath.toFile().listFiles { pathname -> pathname.name == "etc" }!!.isEmpty()) {
      originalPath = originalPath.parent
    } else {
      originalPath = originalPath.resolve("etc")
      break
    }
  }
  return originalPath.toAbsolutePath().toString()
}
