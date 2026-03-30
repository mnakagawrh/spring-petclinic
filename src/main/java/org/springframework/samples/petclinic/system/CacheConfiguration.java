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

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Spring Boot used JCache to configure a {@code vets} cache.
 * <p>
 * Quarkus uses {@code quarkus-cache} with Caffeine; the {@code vets} cache is configured in
 * {@code application.properties} and {@link org.springframework.samples.petclinic.vet.VetRepository}
 * uses {@code io.quarkus.cache.CacheResult}.
 * </p>
 */
@ApplicationScoped
public class CacheConfiguration {

}
