/*
 * Copyright 2027 Felix Tetteh Akwerh
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.b2international.snowowl.core.request.suggest;

import static org.junit.Assert.assertEquals;

import java.util.List;

import org.junit.Test;

import com.b2international.snowowl.core.ResourceTypeConverter;
import com.b2international.snowowl.core.ServiceProvider;
import com.b2international.snowowl.core.plugin.ClassPathScanner;

public class ConceptSuggestionContextTest {

	private static final ServiceProvider SERVICES = ServiceProvider.EMPTY.inject()
			.bind(ResourceTypeConverter.Registry.class, new ResourceTypeConverter.Registry(
					new ClassPathScanner(ConceptSuggestionContextTest.class.getPackageName())))
			.build();

	private ConceptSuggestionContext context(String text) {
		return new ConceptSuggestionContext(SERVICES, "SNOMEDCT", List.of(text), List.of(), null, List.of());
	}

	@Test
	public void filterStopwordsBeforeLimitingAndCacheBySetting() {
		var context = context("THE the the pain pain foot");
		assertEquals(List.of("pain", "foot"), context.topTokens(2, 0, false));
		assertEquals(List.of("the", "pain"), context.topTokens(2, 0, false, false));
		assertEquals(List.of("pain", "foot"), context.topTokens(2, 0, false, true));
	}

	@Test
	public void keepSingleStopwordOnlyWhenRequested() {
		var context = context("A");
		assertEquals(List.of("a"), context.topTokens(1, 0, false, false));
		assertEquals(List.of(), context.topTokens(1, 0, false));
		assertEquals(List.of(), context.topTokens(1, 2, false, false));
	}
}
