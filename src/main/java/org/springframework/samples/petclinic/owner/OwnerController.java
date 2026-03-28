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
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;

import org.springframework.samples.petclinic.owner.OwnerRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@ApplicationScoped
@Path("/owners")
public class OwnerController {

    private static final String VIEWS_OWNER_CREATE_OR_UPDATE_FORM = "owners/createOrUpdateOwnerForm";

    @PersistenceContext
    private OwnerRepository owners;

    @GET
    @Path("/new")
    public TemplateInstance initCreationForm(@Inject Template template) {
        return template.data("owner", new Owner()).instance();
    }

    @POST
    @Path("/new")
    public Response processCreationForm(@Valid Owner owner) {
        this.owners.save(owner);
        UriBuilder uriBuilder = new UriBuilder()
                .path("/owners/{id}")
                .replace("{id}", String.valueOf(owner.getId()));
        return Response.seeOther(uriBuilder.build()).build();
    }

    @GET
    @Path("/find")
    public TemplateInstance initFindForm(@Inject Template template) {
        return template.data("owner", new Owner()).instance();
    }

    @GET
    @Path("")
    public TemplateInstance processFindForm(@QueryParam(name = "page") int page, @Inject Template template) {
        String lastName = "";
        Page<Owner> ownersResults = findPaginatedForOwnersLastName(page, lastName);
        if (ownersResults.isEmpty()) {
            return template.data("message", "not found").instance();
        }
        return addPaginationModel(page, ownersResults, template);
    }

    private TemplateInstance addPaginationModel(int page, Page<Owner> paginated, Template template) {
        List<Owner> listOwners = paginated.getContent();
        return template.data("currentPage", page)
                .data("totalPages", paginated.getTotalPages())
                .data("totalItems", paginated.getTotalElements())
                .data("listOwners", listOwners)
                .instance();
    }

    @GET
    @Path("/{ownerId}/edit")
    public TemplateInstance initUpdateOwnerForm(@Inject Template template, @PathParam("ownerId") int ownerId) {
        Owner owner = new Owner();
        owner.setId(ownerId);
        return template.data("owner", owner).instance();
    }

    @POST
    @Path("/{ownerId}/edit")
    public Response processUpdateOwnerForm(@Valid Owner owner, @PathParam("ownerId") int ownerId) {
        if (!Objects.equals(owner.getId(), ownerId)) {
            throw new IllegalArgumentException("Owner ID mismatch");
        }
        this.owners.save(owner);
        UriBuilder uriBuilder = new UriBuilder()
                .path("/owners/{id}")
                .replace("{id}", String.valueOf(ownerId));
        return Response.seeOther(uriBuilder.build()).build();
    }

    @GET
    @Path("/{ownerId}")
    public TemplateInstance showOwner(@PathParam("ownerId") int ownerId, @Inject Template template) {
        Optional<Owner> optionalOwner = this.owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException("Owner not found"));
        return template.data("owner", owner).instance();
    }

    private Page<Owner> findPaginatedForOwnersLastName(int page, String lastName) {
        int pageSize = 5;
        return owners.findByLastNameStartingWith(lastName, Page.of(page - 1, pageSize));
    }
}