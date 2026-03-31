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
import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;
import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Objects;

/**
 * Instructs JAX-RS on how to parse and print elements of type 'PetType'.
 * It provides a ParamConverter for PetType, allowing it to be used directly
 * in JAX-RS resource method parameters (e.g., @QueryParam, @PathParam).
 *
 * @author Mark Fisher
 * @author Juergen Hoeller
 * @author Michael Isvy
 */
@Provider
@ApplicationScoped
public class PetTypeFormatter implements ParamConverterProvider {

	private final PetTypeRepository types;

	public PetTypeFormatter(PetTypeRepository types) {
		this.types = types;
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T> ParamConverter<T> getConverter(Class<T> rawType, Type genericType, Annotation[] annotations) {
		if (!rawType.equals(PetType.class)) {
			return null; // We are not interested in this type
		}

		return (ParamConverter<T>) new ParamConverter<PetType>() {
			@Override
			public PetType fromString(String value) {
				if (value == null || value.isEmpty()) {
					return null;
				}
				Collection<PetType> findPetTypes = PetTypeFormatter.this.types.findPetTypes();
				for (PetType type : findPetTypes) {
					if (Objects.equals(type.getName(), value)) {
						return type;
					}
				}
				throw new IllegalArgumentException("type not found: " + value);
			}

			@Override
			public String toString(PetType value) {
				if (value == null) {
					return null;
				}
				String name = value.getName();
				return name != null ? name : "<null>";
			}
		};
	}

}