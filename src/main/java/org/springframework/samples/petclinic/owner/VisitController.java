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

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;
import org.springframework.samples.petclinic.owner.model.Owner;
import org.springframework.samples.petclinic.owner.model.Pet;
import org.springframework.samples.petclinic.owner.model.Visit;
import io.quarkus.qute.Template;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
@Path("/owners/{ownerId}/pets/{petId}/visits")
class VisitController {

    private final OwnerRepository owners;

    public VisitController(OwnerRepository owners) {
        this.owners = owners;
    }

    @GET
    @Path("/new")
    public TemplateInstance initNewVisitForm(@Inject Template template) {
        return template.data("title", "Create New Visit").instance();
    }

    @POST
    @Path("/new")
    public Response processNewVisitForm(
            @Valid Visit visit,
            @PathParam("ownerId") int ownerId,
            @PathParam("petId") int petId) throws ConstraintViolationException {

        try {
            Optional<Owner> optionalOwner = owners.findById(ownerId);
            Owner owner = optionalOwner.orElseThrow(() -> new EntityNotFoundException(
                    "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));

            Pet pet = owner.getPet(petId);
            if (pet == null) {
                throw new EntityNotFoundException(
                        "Pet with id " + petId + " not found for owner with id " + ownerId + ".");
            }

            visit.setPet(pet);
            pet.addVisit(visit);
            owner.addVisit(petId, visit);
            owners.save(owner);

            UriBuilder uriBuilder = new UriBuilder()
                    .path("/owners/{id}", ownerId)
                    .build();

            return Response.seeOther(uriBuilder.build()).build();
        } catch (ConstraintViolationException e) {
            return Response.status(400).entity("Validation failed").build();
        }
    }
}