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

import jakarta.persistence.PersistenceContext;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.PetTypeRepository;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import io.quarkus.qute.TemplateInstance;

@ApplicationScoped
@Path("/owners/{ownerId}/pets")
public class PetController {

    private static final String VIEWS_PETS_CREATE_OR_UPDATE_FORM = "pets/createOrUpdatePetForm";

    @PersistenceContext
    private OwnerRepository owners;

    @PersistenceContext
    private PetTypeRepository types;

    public PetController(OwnerRepository owners, PetTypeRepository types) {
        this.owners = owners;
        this.types = types;
    }

    @GET
    @Path("/new")
    @Produces("text/html")
    public TemplateInstance initCreationForm(Owner owner) {
        Pet pet = new Pet();
        owner.addPet(pet);
        return TemplateInstance.of(VIEWS_PETS_CREATE_OR_UPDATE_FORM);
    }

    @POST
    @Path("/new")
    @Produces("text/html")
    public Response processCreationForm(@Valid Pet pet, BindingResult result, Owner owner) {
        try {
            if (StringUtils.hasText(pet.getName()) && pet.isNew() && owner.getPet(pet.getName(), true) != null) {
                result.rejectValue("name", "duplicate", "already exists");
            }

            LocalDate currentDate = LocalDate.now();
            if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
                result.rejectValue("birthDate", "typeMismatch.birthDate");
            }

            if (result.hasErrors()) {
                throw new ConstraintViolationException("Validation failed");
            }

            owner.addPet(pet);
            this.owners.save(owner);

            UriBuilder uriBuilder = new UriBuilder()
                    .path("/owners/{ownerId}")
                    .replace("{ownerId}", String.valueOf(owner.getId()))
                    .queryParam("message", "New Pet has been Added");
            return Response.seeOther(uriBuilder.build()).build();
        } catch (ConstraintViolationException e) {
            return Response.status(400).entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("/{petId}/edit")
    @Produces("text/html")
    public TemplateInstance initUpdateForm() {
        return TemplateInstance.of(VIEWS_PETS_CREATE_OR_UPDATE_FORM);
    }

    @POST
    @Path("/{petId}/edit")
    @Produces("text/html")
    public Response processUpdateForm(@Valid Pet pet, BindingResult result, Owner owner) {
        try {
            String petName = pet.getName();

            if (StringUtils.hasText(petName)) {
                Pet existingPet = owner.getPet(petName, false);
                if (existingPet != null && !Objects.equals(existingPet.getId(), pet.getId())) {
                    result.rejectValue("name", "duplicate", "already exists");
                }
            }

            LocalDate currentDate = LocalDate.now();
            if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
                result.rejectValue("birthDate", "typeMismatch.birthDate");
            }

            if (result.hasErrors()) {
                throw new ConstraintViolationException("Validation failed");
            }

            updatePetDetails(owner, pet);

            UriBuilder uriBuilder = new UriBuilder()
                    .path("/owners/{ownerId}")
                    .replace("{ownerId}", String.valueOf(owner.getId()))
                    .queryParam("message", "Pet details has been edited");
            return Response.seeOther(uriBuilder.build()).build();
        } catch (ConstraintViolationException e) {
            return Response.status(400).entity(e.getMessage()).build();
        }
    }

    private void updatePetDetails(Owner owner, Pet pet) {
        Integer id = pet.getId();
        Assert.state(id != null, "'pet.getId()' must not be null");
        Pet existingPet = owner.getPet(id);
        if (existingPet != null) {
            existingPet.setName(pet.getName());
            existingPet.setBirthDate(pet.getBirthDate());
            existingPet.setType(pet.getType());
        } else {
            owner.addPet(pet);
        }
        this.owners.save(owner);
    }

    @ModelAttribute
    public Collection<PetType> populatePetTypes() {
        return this.types.findPetTypes();
    }

    @ModelAttribute
    public Owner findOwner(@PathParam("ownerId") int ownerId) {
        Optional<Owner> optionalOwner = this.owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
        return owner;
    }

    @ModelAttribute
    public Pet findPet(@PathParam("ownerId") int ownerId,
            @PathParam("petId") Integer petId) {

        if (petId == null) {
            return new Pet();
        }

        Optional<Owner> optionalOwner = this.owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
        return owner.getPet(petId);
    }
}