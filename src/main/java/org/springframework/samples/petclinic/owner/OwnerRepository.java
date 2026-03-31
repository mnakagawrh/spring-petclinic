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

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repository class for <code>Owner</code> domain objects.
 * This class implements the Panache repository pattern.
 * For more information, see: https://quarkus.io/guides/hibernate-orm-panache
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Michael Isvy
 * @author Wick Dynex
 */
@ApplicationScoped
public class OwnerRepository implements PanacheRepositoryBase<Owner, Integer> {

	/**
	 * Retrieve a query for {@link Owner}s from the data store by last name. The query
	 * will find all owners whose last name <i>starts</i> with the given name.
	 * @param lastName Value to search for
	 * @return a {@link PanacheQuery} for matching {@link Owner}s.
	 */
	public PanacheQuery<Owner> findByLastNameStartingWith(String lastName) {
		return find("lastName like ?1", lastName + "%");
	}

}