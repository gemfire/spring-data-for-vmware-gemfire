/*
 * Copyright 2022-2024 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package org.springframework.data.gemfire.config.annotation;

import org.springframework.context.annotation.ImportSelector;
import org.springframework.core.type.AnnotationMetadata;
import org.springframework.util.ClassUtils;

/**
 * An {@link ImportSelector} that imports {@link ApacheShiroSecurityConfiguration} only when Apache Shiro
 * is present on the application classpath.
 *
 * Apache Shiro is not a runtime dependency of Spring Data for VMware GemFire. Referencing
 * {@link ApacheShiroSecurityConfiguration} by name, rather than by class literal in
 * {@link EnableSecurity @EnableSecurity}, ensures that class (and its Shiro types) is never loaded
 * unless the user explicitly adds Shiro.
 *
 * @see EnableSecurity
 * @see ApacheShiroSecurityConfiguration
 */
public class ApacheShiroImportSelector implements ImportSelector {

	static final String APACHE_SHIRO_SPRING_CLASS_NAME = "org.apache.shiro.lang.util.Initializable";

	@Override
	public String[] selectImports(AnnotationMetadata importingClassMetadata) {

		return ClassUtils.isPresent(APACHE_SHIRO_SPRING_CLASS_NAME, getClass().getClassLoader())
			? new String[] { "org.springframework.data.gemfire.config.annotation.ApacheShiroSecurityConfiguration" }
			: new String[0];
	}
}
