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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.lang.annotation.Annotation;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import jakarta.ws.rs.ext.ParamConverter;

/**
 * Tests for {@link PetTypeFormatter} as a JAX-RS {@link jakarta.ws.rs.ext.ParamConverterProvider}.
 */
@ExtendWith(MockitoExtension.class)
class PetTypeFormatterTests {

	@Mock
	private PetTypeRepository types;

	private PetTypeFormatter petTypeFormatter;

	@BeforeEach
	void setup() {
		this.petTypeFormatter = new PetTypeFormatter(types);
	}

	@SuppressWarnings("unchecked")
	private ParamConverter<PetType> converter() {
		return (ParamConverter<PetType>) petTypeFormatter.getConverter(PetType.class, PetType.class, new Annotation[0]);
	}

	@Test
	void toStringPrintsName() {
		PetType petType = new PetType();
		petType.setName("Hamster");
		String petTypeName = converter().toString(petType);
		assertThat(petTypeName).isEqualTo("Hamster");
	}

	@Test
	void shouldParse() {
		given(types.findPetTypes()).willReturn(makePetTypes());
		PetType petType = converter().fromString("Bird");
		assertThat(petType.getName()).isEqualTo("Bird");
	}

	@Test
	void shouldThrowWhenUnknown() {
		given(types.findPetTypes()).willReturn(makePetTypes());
		Assertions.assertThrows(IllegalArgumentException.class, () -> converter().fromString("Fish"));
	}

	private List<PetType> makePetTypes() {
		List<PetType> petTypes = new ArrayList<>();
		petTypes.add(new PetType() {
			{
				setName("Dog");
			}
		});
		petTypes.add(new PetType() {
			{
				setName("Bird");
			}
		});
		return petTypes;
	}

}
