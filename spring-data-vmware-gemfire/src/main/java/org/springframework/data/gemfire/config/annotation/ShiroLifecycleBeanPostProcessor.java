/*
 * Copyright 2022-2024 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package org.springframework.data.gemfire.config.annotation;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.shiro.lang.util.Destroyable;
import org.apache.shiro.lang.util.Initializable;
import org.springframework.beans.FatalBeanException;
import org.springframework.beans.factory.config.DestructionAwareBeanPostProcessor;
import org.springframework.core.PriorityOrdered;

/**
 * A Spring {@link DestructionAwareBeanPostProcessor} that calls the Apache Shiro lifecycle callbacks
 * on Spring managed beans: {@link Initializable#init()} before initialization
 * and {@link Destroyable#destroy()} before destruction.
 *
 * This replaces {@code org.apache.shiro.spring.LifecycleBeanPostProcessor} so that SDG depends only on
 * {@code shiro-core}, and not on {@code shiro-spring}.
 *
 * @see Initializable
 * @see Destroyable
 * @see ApacheShiroSecurityConfiguration
 */
public class ShiroLifecycleBeanPostProcessor implements DestructionAwareBeanPostProcessor, PriorityOrdered {

	private final Log logger = LogFactory.getLog(getClass());

	private final int order;

	public ShiroLifecycleBeanPostProcessor() {
		this(LOWEST_PRECEDENCE);
	}

	public ShiroLifecycleBeanPostProcessor(int order) {
		this.order = order;
	}

	@Override
	public int getOrder() {
		return this.order;
	}

	@Override
	public Object postProcessBeforeInitialization(Object bean, String beanName) {

		if (bean instanceof Initializable initializable) {

			try {
				if (logger.isDebugEnabled()) {
					logger.debug("Initializing bean [" + beanName + "]...");
				}

				initializable.init();
			}
			catch (Exception cause) {
				throw new FatalBeanException("Error initializing bean [" + beanName + "]", cause);
			}
		}

		return bean;
	}

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) {
		return bean;
	}

	@Override
	public void postProcessBeforeDestruction(Object bean, String beanName) {

		if (bean instanceof Destroyable destroyable) {

			try {
				if (logger.isDebugEnabled()) {
					logger.debug("Destroying bean [" + beanName + "]...");
				}

				destroyable.destroy();
			}
			catch (Exception cause) {
				throw new FatalBeanException("Error destroying bean [" + beanName + "]", cause);
			}
		}
	}
}
