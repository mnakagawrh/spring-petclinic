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

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * <code>Validator</code> for <code>Pet</code> forms.
 * <p>
 * We're now using Bean Validation with ConstraintValidator.
 * </p>
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 */
public class PetValidator implements ConstraintValidator<Pet, ?> {

    @Override
    public void validate(Pet pet, ConstraintValidatorContext context) {
        String name = pet.getName();
        if (name == null || name.trim().isEmpty()) {
            context.addConstraintViolation(
                new ConstraintValidatorContext.ConstraintViolationBuilder()
                    .propertyPath("name")
                    .message("Name is required")
                    .build()
            );
        }

        if (pet.isNew() && pet.getType() == null) {
            context.addConstraintViolation(
                new ConstraintValidatorContext.ConstraintViolationBuilder()
                    .propertyPath("type")
                    .message("Type is required")
                    .build()
            );
        }

        if (pet.getBirthDate() == null) {
            context.addConstraintViolation(
                new ConstraintValidatorContext.ConstraintViolationBuilder()
                    .propertyPath("birthDate")
                    .message("Birth Date is required")
                    .build()
            );
        }
    }

    /**
     * This Validator validates *just* Pet instances
     */
    @Override
    public boolean supports(Class<?> clazz) {
        return Pet.class.isAssignableFrom(clazz);
    }

}