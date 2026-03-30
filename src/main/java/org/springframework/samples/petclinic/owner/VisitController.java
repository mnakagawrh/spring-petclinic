/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the License);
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

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

@ApplicationScoped
@Path("/owners/{ownerId}/pets/{petId}/visits")
class VisitController {

	private final OwnerRepository owners;

	@Inject
	@Location("pets/createOrUpdateVisitForm.html")
	Template visitForm;

	@Inject
	public VisitController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initNewVisitForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId) {
		return visitForm.data("visit", new Visit()).data("ownerId", ownerId).data("petId", petId);
	}

	@POST
	@Path("/new")
	public Response processNewVisitForm(@Valid Visit visit, @PathParam("ownerId") int ownerId,
			@PathParam("petId") int petId) {
		var owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new EntityNotFoundException(
				"Owner not found with id: " + ownerId));

		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new EntityNotFoundException("Pet with id " + petId + " not found for owner " + ownerId);
		}

		visit.setPet(pet);
		pet.addVisit(visit);
		owner.addVisit(petId, visit);
		owners.persist(owner);

		return Response.seeOther(UriBuilder.fromPath("/owners/{id}").build(ownerId)).build();
	}
}
