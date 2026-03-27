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

import java.util.Map;
import java.util.Optional;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

import org.springframework.samples.petclinic.Pet;
import org.springframework.samples.petclinic.Visit;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Dave Syer
 * @author Wick Dynex
 */
@Path("/owners/{ownerId}/pets/{petId}/visits")
class VisitController {

    @Inject
    OwnerRepository owners;

    @GET
    @Path("/new")
    @Produces("text/html")
    public Response initNewVisitForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId) {
        Optional<Owner> optionalOwner = owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));

        Pet pet = owner.getPet(petId);
        if (pet == null) {
            throw new IllegalArgumentException(
                    "Pet with id " + petId + " not found for owner with id " + ownerId + ".");
        }

        Visit visit = new Visit();
        pet.addVisit(visit);

        // Assuming a template engine like thymeleaf or freemarker is used
        // to render the createOrUpdateVisitForm
        return Response.ok("pets/createOrUpdateVisitForm").build();
    }

    @POST
    @Path("/new")
    @Consumes("application/x-www-form-urlencoded")
    @Produces("text/html")
    public Response processNewVisitForm(@PathParam("ownerId") int ownerId, @PathParam("petId") int petId, @Valid Visit visit) {
        Optional<Owner> optionalOwner = owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));

        Pet pet = owner.getPet(petId);
        if (pet == null) {
            throw new IllegalArgumentException(
                    "Pet with id " + petId + " not found for owner with id " + ownerId + ".");
        }

        owner.addVisit(petId, visit);
        this.owners.save(owner);

        // Assuming a redirect to a success page
        return Response.seeOther(Response.uri("/owners/" + ownerId)).build();
    }
}