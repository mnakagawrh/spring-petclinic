/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.system;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * Applies the {@code lang} query parameter (same as Spring's {@code LocaleChangeInterceptor}).
 */
@PreMatching
@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class LocaleChangeFilter implements ContainerRequestFilter {

	static final String LOCALE_PROPERTY = LocaleChangeFilter.class.getName() + ".locale";

	@Override
	public void filter(ContainerRequestContext requestContext) throws IOException {
		List<String> langs = requestContext.getUriInfo().getQueryParameters().get("lang");
		if (langs == null || langs.isEmpty()) {
			return;
		}
		String tag = langs.get(0);
		if (tag == null || tag.isBlank()) {
			return;
		}
		Locale locale = Locale.forLanguageTag(tag.replace('_', '-'));
		requestContext.setProperty(LOCALE_PROPERTY, locale);
	}
}
