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

/**
 * Validator for {@link Pet} forms (same rules as the Spring MVC version).
 * <p>
 * The original used Spring's {@code Validator} and {@code Errors}; here we use {@link PetValidationErrors}.
 * </p>
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 */
@ApplicationScoped
public class PetValidator {

	private static final String REQUIRED = "required";

	public void validate(Pet pet, PetValidationErrors errors) {
		String name = pet.getName();
		if (name == null || name.trim().isEmpty()) {
			errors.rejectValue("name", REQUIRED);
		}

		if (pet.isNew() && pet.getType() == null) {
			errors.rejectValue("type", REQUIRED);
		}

		if (pet.getBirthDate() == null) {
			errors.rejectValue("birthDate", REQUIRED);
		}
	}

	/**
	 * This validator applies only to {@link Pet} instances (same contract as Spring's {@code Validator#supports}).
	 */
	public boolean supports(Class<?> clazz) {
		return Pet.class.isAssignableFrom(clazz);
	}
}
