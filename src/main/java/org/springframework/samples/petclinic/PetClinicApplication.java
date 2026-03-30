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

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.QuarkusApplication;
import io.quarkus.runtime.annotations.QuarkusMain;

/**
 * PetClinic application entry point (Quarkus).
 * <p>
 * Replaces Spring Boot's {@code SpringApplication.run}; the executable JAR still works without this
 * class, but keeping it preserves the same top-level type as the original project.
 * </p>
 * <p>
 * {@link QuarkusApplication#run} must not return until shutdown, otherwise Quarkus exits immediately
 * (see Quarkus lifecycle guide). {@link Quarkus#waitForExit()} blocks until the process is stopped.
 * </p>
 *
 * @author Dave Syer
 */
@QuarkusMain
public class PetClinicApplication implements QuarkusApplication {

	@Override
	public int run(String... args) {
		Quarkus.waitForExit();
		return 0;
	}
}
