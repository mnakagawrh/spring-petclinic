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
package org.springframework.samples.petclinic.owner;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.text.ParseException;
import java.util.Collection;
import java.util.Locale;
import java.util.Objects;

/**
 * Parses and prints {@link PetType} values (same behaviour as Spring's {@code Formatter&lt;PetType&gt;}).
 * <p>
 * JAX-RS uses {@link PetTypeParamConverter}, which delegates to this bean.
 * </p>
 *
 * @author Mark Fisher
 * @author Juergen Hoeller
 * @author Michael Isvy
 */
@ApplicationScoped
public class PetTypeFormatter {

	private final PetTypeRepository types;

	@Inject
	public PetTypeFormatter(PetTypeRepository types) {
		this.types = types;
	}

	public String print(PetType petType, Locale locale) {
		String name = petType != null ? petType.getName() : null;
		return name != null ? name : "<null>";
	}

	public PetType parse(String text, Locale locale) throws ParseException {
		Collection<PetType> findPetTypes = this.types.findPetTypes();
		for (PetType type : findPetTypes) {
			if (Objects.equals(type.getName(), text)) {
				return type;
			}
		}
		throw new ParseException("type not found: " + text, 0);
	}
}
