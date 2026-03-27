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

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

import org.springframework.samples.petclinic.Owner;
import org.springframework.samples.petclinic.OwnerRepository;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
@Path("/owners")
class OwnerController {

    private static final String VIEWS_OWNER_CREATE_OR_UPDATE_FORM = "owners/createOrUpdateOwnerForm";

    private final OwnerRepository owners;

    @Inject
    public OwnerController(OwnerRepository owners) {
        this.owners = owners;
    }

    @GET
    @Path("/new")
    @Produces("text/html")
    public Response initCreationForm() {
        return Response.ok(VIEWS_OWNER_CREATE_OR_UPDATE_FORM).build();
    }

    @POST
    @Path("/new")
    @Consumes("application/x-www-form-urlencoded")
    @Produces("text/html")
    public Response processCreationForm(Owner owner) {
        // Note: Validation and error handling need to be implemented
        this.owners.save(owner);
        return Response.ok("redirect:/owners/" + owner.getId()).build();
    }

    @GET
    @Path("/find")
    @Produces("text/html")
    public Response initFindForm() {
        return Response.ok("owners/findOwners").build();
    }

    @GET
    @Path("")
    @Produces("text/html")
    public Response processFindForm(@jakarta.ws.rs.QueryParam("lastName") String lastName) {
        // allow parameterless GET request for /owners to return all records
        if (lastName == null) {
            lastName = ""; // empty string signifies broadest possible search
        }

        // find owners by last name
        List<Owner> ownersResults = findOwnersForLastName(lastName);
        if (ownersResults.isEmpty()) {
            // no owners found
            return Response.ok("owners/findOwners").build();
        }

        if (ownersResults.size() == 1) {
            // 1 owner found
            Owner owner = ownersResults.get(0);
            return Response.ok("redirect:/owners/" + owner.getId()).build();
        }

        // multiple owners found
        return Response.ok("owners/ownersList").build();
    }

    private List<Owner> findOwnersForLastName(String lastname) {
        return owners.findByLastNameStartingWith(lastname);
    }

    @GET
    @Path("/{ownerId}/edit")
    @Produces("text/html")
    public Response initUpdateOwnerForm(@PathParam("ownerId") int ownerId) {
        return Response.ok(VIEWS_OWNER_CREATE_OR_UPDATE_FORM).build();
    }

    @POST
    @Path("/{ownerId}/edit")
    @Consumes("application/x-www-form-urlencoded")
    @Produces("text/html")
    public Response processUpdateOwnerForm(Owner owner, @PathParam("ownerId") int ownerId) {
        // Note: Validation and error handling need to be implemented
        if (!Objects.equals(owner.getId(), ownerId)) {
            // Handle ID mismatch
        }
        owner.setId(ownerId);
        this.owners.save(owner);
        return Response.ok("redirect:/owners/" + ownerId).build();
    }

    /**
     * Custom handler for displaying an owner.
     * @param ownerId the ID of the owner to display
     * @return a Response with the model attributes for the view
     */
    @GET
    @Path("/{ownerId}")
    @Produces("text/html")
    public Response showOwner(@PathParam("ownerId") int ownerId) {
        Optional<Owner> optionalOwner = this.owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
        return Response.ok("owners/ownerDetails").build();
    }

}