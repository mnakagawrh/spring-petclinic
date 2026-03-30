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
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.time.LocalDate;
import java.util.Objects;

@ApplicationScoped
@Path("/owners/{ownerId}/pets")
public class PetController {

	@Inject
	OwnerRepository owners;

	@Inject
	PetTypeRepository types;

	@Inject
	PetValidator petValidator;

	@Inject
	@Location("pets/createOrUpdatePetForm.html")
	Template petForm;

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm(@PathParam("ownerId") int ownerId) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new jakarta.ws.rs.NotFoundException("Owner not found"));
		Pet pet = new Pet();
		owner.addPet(pet);
		return petForm.data("owner", owner).data("pet", pet).data("types", types.findPetTypes());
	}

	@POST
	@Path("/new")
	public Response processCreationForm(@PathParam("ownerId") int ownerId, @Valid Pet pet) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new jakarta.ws.rs.NotFoundException("Owner not found"));

		MappedPetValidationErrors validationErrors = new MappedPetValidationErrors();
		petValidator.validate(pet, validationErrors);
		if (validationErrors.hasErrors()) {
			return Response.status(Response.Status.BAD_REQUEST).entity(validationErrors.asMap().toString()).build();
		}

		if (pet.getName() != null && !pet.getName().isBlank() && pet.isNew()
				&& owner.getPet(pet.getName(), true) != null) {
			return Response.status(Response.Status.BAD_REQUEST).entity("Duplicate pet name").build();
		}
		LocalDate currentDate = LocalDate.now();
		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
			return Response.status(Response.Status.BAD_REQUEST).entity("Invalid birth date").build();
		}

		owner.addPet(pet);
		owners.persist(owner);
		return Response.seeOther(UriBuilder.fromPath("/owners/{id}")
			.resolveTemplate("id", owner.getId())
			.queryParam("message", "New Pet has been Added")
			.build()).build();
	}

	@GET
	@Path("/{petId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new jakarta.ws.rs.NotFoundException("Owner not found"));
		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new jakarta.ws.rs.NotFoundException("Pet not found");
		}
		return petForm.data("owner", owner).data("pet", pet).data("types", types.findPetTypes());
	}

	@POST
	@Path("/{petId}/edit")
	public Response processUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId,
			@Valid Pet pet) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new jakarta.ws.rs.NotFoundException("Owner not found"));

		String petName = pet.getName();
		if (petName != null && !petName.isBlank()) {
			Pet existingPet = owner.getPet(petName, false);
			if (existingPet != null && !Objects.equals(existingPet.getId(), pet.getId())) {
				return Response.status(Response.Status.BAD_REQUEST).entity("Duplicate pet name").build();
			}
		}
		LocalDate currentDate = LocalDate.now();
		if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
			return Response.status(Response.Status.BAD_REQUEST).entity("Invalid birth date").build();
		}

		MappedPetValidationErrors updateErrors = new MappedPetValidationErrors();
		petValidator.validate(pet, updateErrors);
		if (updateErrors.hasErrors()) {
			return Response.status(Response.Status.BAD_REQUEST).entity(updateErrors.asMap().toString()).build();
		}

		updatePetDetails(owner, pet, petId);
		return Response.seeOther(UriBuilder.fromPath("/owners/{id}")
			.resolveTemplate("id", owner.getId())
			.queryParam("message", "Pet details has been edited")
			.build()).build();
	}

	private void updatePetDetails(Owner owner, Pet pet, int petIdFromPath) {
		Integer id = pet.getId();
		if (id == null) {
			throw new IllegalStateException("pet.getId() must not be null");
		}
		Pet existingPet = owner.getPet(id);
		if (existingPet != null) {
			existingPet.setName(pet.getName());
			existingPet.setBirthDate(pet.getBirthDate());
			existingPet.setType(pet.getType());
		}
		else {
			owner.addPet(pet);
		}
		owners.persist(owner);
	}
}
