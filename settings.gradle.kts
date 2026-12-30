/*
 * Copyright 2024 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */


pluginManagement {
  includeBuild("build-tools/publishing")
  includeBuild("build-tools/convention-plugins")
  repositories {
    maven { url = uri("https://repo.spring.io/milestone") }
    gradlePluginPortal()
  }
}

include("spring-data-vmware-gemfire")

project(":spring-data-vmware-gemfire").name = "spring-data-vmware-gemfire"

rootProject.name = "spring-data-for-vmware-gemfire"

dependencyResolutionManagement {
  versionCatalogs {
    create("libs") {
      overrideProperty("annotationApiVersion")
      overrideProperty("antlrVersion")
      overrideProperty("aspectJVersion")
      overrideProperty("assertJVersion")
      overrideProperty("awaitilityVersion")
      overrideProperty("cacheApiVersion")
      overrideProperty("cdiApiVersion")
      overrideProperty("derbyVersion")
      overrideProperty("gemfireVersion")
      overrideProperty("googleCloudStorageVersion")
      overrideProperty("interceptorApiVersion")
      overrideProperty("jUnitJupiterVersion")
      overrideProperty("jUnitVersion")
      overrideProperty("jacksonVersion")
      overrideProperty("log4JVersion")
      overrideProperty("logbackVersion")
      overrideProperty("lombokPluginVersion")
      overrideProperty("lombokVersion")
      overrideProperty("mockitoVersion")
      overrideProperty("multithreadedTCVersion")
      overrideProperty("openWebBeansVersion")
      overrideProperty("shiroVersion")
      overrideProperty("snappyVersion")
      overrideProperty("springBootVersion")
      overrideProperty("springDataVersion")
      overrideProperty("springDependencyManagementVersion")
      overrideProperty("springFrameworkVersion")
      overrideProperty("springShellVersion")
      overrideProperty("versionCatalogUpdateVersion")
      overrideProperty("versionsVersion")
    }
  }
}

// Gradle has no built-in way to override a version catalog value from the command line
// (https://github.com/gradle/gradle/issues/20070). Overriding it in settings is the
// supported approach: pass -P<versionName>=<version> or -D<versionName>=<version>.
fun VersionCatalogBuilder.overrideProperty(property: String) {
  val value = System.getProperty(property)
    ?: (settings as? ExtensionAware)?.extensions?.extraProperties?.let {
      if (it.has(property)) it.get(property) as? String else null
    }
  if (value != null) {
    logger.debug("Overriding $property: $value")
    version(property, value)
  }
}
