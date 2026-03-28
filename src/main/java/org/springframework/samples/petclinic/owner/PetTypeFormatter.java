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

import jakarta.inject.Inject;
import jakarta.ws.rs.ext.ParamConverter;
import jakarta.ws.rs.ext.ParamConverterProvider;

import java.util.Collection;
import java.util.Locale;

/**
 * Converts between PetType and its string representation.
 */
public class PetTypeParamConverter implements ParamConverter<PetType> {

    private final PetTypeRepository types;

    @Inject
    public PetTypeParamConverter(PetTypeRepository types) {
        this.types = types;
    }

    @Override
    public PetType from(String value, Locale locale) {
        if (value == null) {
            return null;
        }
        Collection<PetType> findPetTypes = this.types.findPetTypes();
        for (PetType type : findPetTypes) {
            if (Objects.equals(type.getName(), value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("type not found: " + value);
    }

    @Override
    public String to(PetType petType, Locale locale) {
        return petType != null ? petType.getName() : "";
    }
}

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

import jakarta.annotation.Priority;
import jakarta.ws.rs.ext.ParamConverterProvider;
import jakarta.ws.rs.ext.Provider;

import java.util.Locale;

/**
 * Provides the PetType ParamConverter.
 */
@Provider
public class PetTypeParamConverterProvider implements ParamConverterProvider {

    @Inject
    private PetTypeRepository types;

    @Override
    public <T> ParamConverter<T> getParamConverter(Class<T> type, String name) {
        return new PetTypeParamConverter(types);
    }
}