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

package org.springframework.samples.petclinic;

/**
 * Spring Boot 3 GraalVM native image support used {@code RuntimeHintsRegistrar} to register
 * resources and serializable types. Quarkus does not use that mechanism.
 * <p>
 * For Quarkus native executables, configure resources and reflection via
 * {@code META-INF/native-image/} properties, {@code @RegisterForReflection}, and extension-specific
 * configuration instead of this class.
 * </p>
 * <p>
 * This type is kept so the package layout stays aligned with the classic spring-petclinic tree.
 * </p>
 */
public final class PetClinicRuntimeHints {

	private PetClinicRuntimeHints() {
	}
}
