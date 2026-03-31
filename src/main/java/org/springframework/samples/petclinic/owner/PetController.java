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
import java.net.URISyntaxException;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Wick Dynex
 */
@ApplicationScoped
@Path("/owners/{ownerId}")
@Produces(MediaType.TEXT_HTML)
class PetController {

	@CheckedTemplate(basePath = "pets")
	public static class Templates {

		public static native TemplateInstance createOrUpdatePetForm(Owner owner, Pet pet, Collection<PetType> types);

		public static native TemplateInstance createOrUpdatePetForm(Owner owner, Pet pet, Collection<PetType> types,
				Map<String, String> errors);

	}

	private final OwnerRepository owners;

	private final PetTypeRepository types;

	@Inject
	public PetController(OwnerRepository owners, PetTypeRepository types) {
		this.owners = owners;
		this.types = types;
	}

	private Owner findOwner(int ownerId) {
		return this.owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new WebApplicationException(
					"Owner not found with id: " + ownerId + ". Please ensure the ID is correct ",
					Response.Status.NOT_FOUND));
	}

	private Collection<PetType> populatePetTypes() {
		return this.types.findPetTypes();
	}

	@GET
	@Path("/pets/new")
	public Response initCreationForm(@PathParam("ownerId") int ownerId) {
		Owner owner = findOwner(ownerId);
		Pet pet = new Pet();
		owner.addPet(pet);
		TemplateInstance template = Templates.createOrUpdatePetForm(owner, pet, populatePetTypes());
		return Response.ok(template).build();
	}

	@POST
	@Path("/pets/new")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response processCreationForm(@PathParam("ownerId") int ownerId, @Valid @BeanParam Pet pet)
			throws URISyntaxException {
		Owner owner = findOwner(ownerId);
		Map<String, String> errors = new HashMap<>();

		if (pet.getName() != null && !pet.getName().isBlank() && pet.isNew()
				&& owner.getPet(pet.getName(), true) != null) {
			errors.put("name", "already exists");
		}

		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "Birth date cannot be in the future");
		}

		if (!errors.isEmpty()) {
			TemplateInstance template = Templates.createOrUpdatePetForm(owner, pet, populatePetTypes(), errors);
			return Response.status(Response.Status.BAD_REQUEST).entity(template).build();
		}

		owner.addPet(pet);
		this.owners.persist(owner);
		return Response.seeOther(new URI("/owners/" + ownerId)).build();
	}

	@GET
	@Path("/pets/{petId}/edit")
	public Response initUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId) {
		Owner owner = findOwner(ownerId);
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new WebApplicationException("Pet not found with id: " + petId, Response.Status.NOT_FOUND);
		}
		TemplateInstance template = Templates.createOrUpdatePetForm(owner, pet, populatePetTypes());
		return Response.ok(template).build();
	}

	@POST
	@Path("/pets/{petId}/edit")
	@Consumes(MediaType.APPLICATION_FORM_URLENCODED)
	public Response processUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId,
			@Valid @BeanParam Pet pet) throws URISyntaxException {

		Owner owner = findOwner(ownerId);
		Map<String, String> errors = new HashMap<>();
		String petName = pet.getName();

		// checking if the pet name already exists for the owner
		if (petName != null && !petName.isBlank()) {
			Pet existingPet = owner.getPet(petName, false);
			if (existingPet != null && !Objects.equals(existingPet.getId(), petId)) {
				errors.put("name", "already exists");
			}
		}

		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(LocalDate.now())) {
			errors.put("birthDate", "Birth date cannot be in the future");
		}

		if (!errors.isEmpty()) {
			pet.setId(petId); // Set ID for form submission URL in template
			TemplateInstance template = Templates.createOrUpdatePetForm(owner, pet, populatePetTypes(), errors);
			return Response.status(Response.Status.BAD_REQUEST).entity(template).build();
		}

		updatePetDetails(owner, pet, petId);
		return Response.seeOther(new URI("/owners/" + ownerId)).build();
	}

	/**
	 * Updates the pet details if it exists.
	 * @param owner The owner of the pet
	 * @param pet The pet with updated details from the form
	 * @param petId The ID of the pet to update
	 */
	private void updatePetDetails(Owner owner, Pet pet, int petId) {
		Pet existingPet = owner.getPet(petId);
		if (existingPet == null) {
			throw new WebApplicationException("Pet not found with id: " + petId, Response.Status.NOT_FOUND);
		}

		// Update existing pet's properties from the form-bound pet
		existingPet.setName(pet.getName());
		existingPet.setBirthDate(pet.getBirthDate());
		existingPet.setType(pet.getType());

		this.owners.persist(owner);
	}

}