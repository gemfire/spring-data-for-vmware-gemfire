/*
 * Copyright 2022-2024 Broadcom. All rights reserved.
 * SPDX-License-Identifier: Apache-2.0
 */
package org.springframework.data.gemfire.config.annotation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.apache.shiro.util.Destroyable;
import org.apache.shiro.util.Initializable;
import org.junit.Test;
import org.springframework.beans.FatalBeanException;
import org.springframework.core.PriorityOrdered;

/**
 * Unit Tests for {@link ShiroLifecycleBeanPostProcessor}.
 *
 * @see org.junit.Test
 * @see org.springframework.data.gemfire.config.annotation.ShiroLifecycleBeanPostProcessor
 */
public class ShiroLifecycleBeanPostProcessorUnitTests {

	private final ShiroLifecycleBeanPostProcessor postProcessor = new ShiroLifecycleBeanPostProcessor();

	@Test
	public void defaultOrderIsLowestPrecedence() {
		assertThat(this.postProcessor.getOrder()).isEqualTo(PriorityOrdered.LOWEST_PRECEDENCE);
	}

	@Test
	public void customOrderIsUsed() {
		assertThat(new ShiroLifecycleBeanPostProcessor(1).getOrder()).isEqualTo(1);
	}

	@Test
	public void initializableBeanIsInitializedBeforeInitialization() {

		TestLifecycleBean bean = new TestLifecycleBean();

		Object result = this.postProcessor.postProcessBeforeInitialization(bean, "testBean");

		assertThat(result).isSameAs(bean);
		assertThat(bean.initCount).isEqualTo(1);
		assertThat(bean.destroyCount).isZero();
	}

	@Test
	public void postProcessAfterInitializationReturnsBeanWithoutCallbacks() {

		TestLifecycleBean bean = new TestLifecycleBean();

		Object result = this.postProcessor.postProcessAfterInitialization(bean, "testBean");

		assertThat(result).isSameAs(bean);
		assertThat(bean.initCount).isZero();
		assertThat(bean.destroyCount).isZero();
	}

	@Test
	public void destroyableBeanIsDestroyedBeforeDestruction() {

		TestLifecycleBean bean = new TestLifecycleBean();

		this.postProcessor.postProcessBeforeDestruction(bean, "testBean");

		assertThat(bean.destroyCount).isEqualTo(1);
		assertThat(bean.initCount).isZero();
	}

	@Test
	public void nonShiroBeanIsIgnored() {

		Object bean = new Object();

		assertThat(this.postProcessor.postProcessBeforeInitialization(bean, "plainBean")).isSameAs(bean);

		this.postProcessor.postProcessBeforeDestruction(bean, "plainBean");
	}

	@Test
	public void initFailureIsWrappedInFatalBeanException() {

		IllegalStateException cause = new IllegalStateException("init failed");

		Initializable bean = () -> { throw cause; };

		assertThatExceptionOfType(FatalBeanException.class)
			.isThrownBy(() -> this.postProcessor.postProcessBeforeInitialization(bean, "failingBean"))
			.withMessageStartingWith("Error initializing bean [failingBean]")
			.withCause(cause);
	}

	@Test
	public void destroyFailureIsWrappedInFatalBeanException() {

		IllegalStateException cause = new IllegalStateException("destroy failed");

		Destroyable bean = () -> { throw cause; };

		assertThatExceptionOfType(FatalBeanException.class)
			.isThrownBy(() -> this.postProcessor.postProcessBeforeDestruction(bean, "failingBean"))
			.withMessageStartingWith("Error destroying bean [failingBean]")
			.withCause(cause);
	}

	private static class TestLifecycleBean implements Initializable, Destroyable {

		int initCount;
		int destroyCount;

		@Override
		public void init() {
			this.initCount++;
		}

		@Override
		public void destroy() {
			this.destroyCount++;
		}
	}
}
