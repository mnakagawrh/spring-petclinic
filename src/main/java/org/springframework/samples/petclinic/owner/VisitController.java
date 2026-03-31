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

import java.net.URI;
import java.util.Optional;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Dave Syer
 * @author Wick Dynex
 */
@Path("/owners/{ownerId}/pets/{petId}/visits")
@ApplicationScoped
class VisitController {

	private final OwnerRepository owners;

	@Inject
	@Location("pets/createOrUpdateVisitForm")
	Template createOrUpdateVisitForm;

	@Inject
	public VisitController(OwnerRepository owners) {
		this.owners = owners;
	}

	private Owner findOwner(int ownerId) {
		return owners.findByIdOptional(ownerId).orElseThrow(
				() -> new IllegalArgumentException("Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
	}

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initNewVisitForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException(
					"Pet with id " + petId + " not found for owner with id " + ownerId + ".");
		}

		Visit visit = new Visit();
		pet.addVisit(visit);

		return createOrUpdateVisitForm.data("owner", owner).data("pet", pet).data("visit", visit);
	}

	@POST
	@Path("/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	@Transactional
	public Response processNewVisitForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId,
			@BeanParam @Valid Visit visit) {
		// In JAX-RS, validation failures on @Valid beans throw a
		// ConstraintViolationException,
		// which is handled by a global ExceptionMapper, so the BindingResult check is
		// removed.

		Owner owner = findOwner(ownerId);
		owner.addVisit(petId, visit);
		this.owners.persist(owner);

		// RedirectAttributes are a Spring MVC concept. Perform a standard HTTP redirect.
		return Response.seeOther(URI.create("/owners/" + ownerId)).build();
	}

}