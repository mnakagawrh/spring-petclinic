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
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import org.springframework.samples.petclinic.Pet;
import org.springframework.samples.petclinic.PetType;
import org.springframework.samples.petclinic.Owner;
import org.springframework.samples.petclinic.OwnerRepository;
import org.springframework.samples.petclinic.PetTypeRepository;

@Path("/owners/{ownerId}")
public class PetController {

    private static final String VIEWS_PETS_CREATE_OR_UPDATE_FORM = "pets/createOrUpdatePetForm";

    @Inject
    OwnerRepository owners;

    @Inject
    PetTypeRepository types;

    @GET
    @Path("/pets/new")
    @Produces("text/html")
    public Response initCreationForm(@PathParam("ownerId") int ownerId) {
        Owner owner = findOwner(ownerId);
        Pet pet = new Pet();
        owner.addPet(pet);
        return Response.ok(VIEWS_PETS_CREATE_OR_UPDATE_FORM).build();
    }

    @POST
    @Path("/pets/new")
    @Consumes("application/x-www-form-urlencoded")
    @Produces("text/html")
    public Response processCreationForm(@PathParam("ownerId") int ownerId, @Valid Pet pet) {
        Owner owner = findOwner(ownerId);
        if (StringUtils.hasText(pet.getName()) && pet.isNew() && owner.getPet(pet.getName(), true) != null) {
            // Handle duplicate pet name error
            return Response.badRequest().build();
        }

        LocalDate currentDate = LocalDate.now();
        if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
            // Handle invalid birth date error
            return Response.badRequest().build();
        }

        owner.addPet(pet);
        owners.save(owner);
        return Response.seeOther(Response.uri("/owners/{ownerId}")).build();
    }

    @GET
    @Path("/pets/{petId}/edit")
    @Produces("text/html")
    public Response initUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId) {
        Owner owner = findOwner(ownerId);
        Pet pet = owner.getPet(petId);
        return Response.ok(VIEWS_PETS_CREATE_OR_UPDATE_FORM).build();
    }

    @POST
    @Path("/pets/{petId}/edit")
    @Consumes("application/x-www-form-urlencoded")
    @Produces("text/html")
    public Response processUpdateForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId, @Valid Pet pet) {
        Owner owner = findOwner(ownerId);
        Pet existingPet = owner.getPet(petId);

        String petName = pet.getName();
        if (StringUtils.hasText(petName)) {
            Pet existingPetWithSameName = owner.getPet(petName, false);
            if (existingPetWithSameName != null && !Objects.equals(existingPetWithSameName.getId(), pet.getId())) {
                // Handle duplicate pet name error
                return Response.badRequest().build();
            }
        }

        LocalDate currentDate = LocalDate.now();
        if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
            // Handle invalid birth date error
            return Response.badRequest().build();
        }

        updatePetDetails(owner, pet);
        return Response.seeOther(Response.uri("/owners/{ownerId}")).build();
    }

    private Owner findOwner(int ownerId) {
        Optional<Owner> optionalOwner = owners.findById(ownerId);
        return optionalOwner.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId));
    }

    private void updatePetDetails(Owner owner, Pet pet) {
        Integer id = pet.getId();
        Pet existingPet = owner.getPet(id);
        if (existingPet != null) {
            existingPet.setName(pet.getName());
            existingPet.setBirthDate(pet.getBirthDate());
            existingPet.setType(pet.getType());
        } else {
            owner.addPet(pet);
        }
        owners.save(owner);
    }

    @GET
    @Path("/petTypes")
    @Produces("application/json")
    public Collection<PetType> populatePetTypes() {
        return types.findPetTypes();
    }
}