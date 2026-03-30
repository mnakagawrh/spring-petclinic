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
import io.quarkus.panache.common.Page;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriBuilder;

import java.util.Objects;

@ApplicationScoped
@Path("/owners")
public class OwnerController {

	@Inject
	OwnerRepository owners;

	@Inject
	@Location("owners/createOrUpdateOwnerForm.html")
	Template createOrUpdateOwnerForm;

	@Inject
	@Location("owners/findOwners.html")
	Template findOwnersTemplate;

	@Inject
	@Location("owners/ownersList.html")
	Template ownersListTemplate;

	@Inject
	@Location("owners/ownerDetails.html")
	Template ownerDetailsTemplate;

	@GET
	@Path("/new")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initCreationForm() {
		return createOrUpdateOwnerForm.data("owner", new Owner());
	}

	@POST
	@Path("/new")
	public Response processCreationForm(@Valid Owner owner) {
		owners.persist(owner);
		return Response.seeOther(UriBuilder.fromPath("/owners/{id}").build(owner.getId())).build();
	}

	@GET
	@Path("/find")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initFindForm() {
		return findOwnersTemplate.data("owner", new Owner());
	}

	@GET
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance processFindForm(@QueryParam("page") @DefaultValue("1") int page,
			@QueryParam("lastName") @DefaultValue("") String lastName) {
		var q = owners.findByLastNameStartingWith(lastName).page(Page.of(page - 1, 5));
		if (q.list().isEmpty()) {
			return findOwnersTemplate.data("message", "not found");
		}
		return ownersListTemplate.data("currentPage", page)
			.data("totalPages", q.pageCount())
			.data("totalItems", q.count())
			.data("listOwners", q.list());
	}

	@GET
	@Path("/{ownerId}/edit")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance initUpdateOwnerForm(@PathParam("ownerId") int ownerId) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new jakarta.ws.rs.NotFoundException("Owner not found"));
		return createOrUpdateOwnerForm.data("owner", owner);
	}

	@POST
	@Path("/{ownerId}/edit")
	public Response processUpdateOwnerForm(@Valid Owner owner, @PathParam("ownerId") int ownerId) {
		if (!Objects.equals(owner.getId(), ownerId)) {
			throw new IllegalArgumentException("Owner ID mismatch");
		}
		owners.persist(owner);
		return Response.seeOther(UriBuilder.fromPath("/owners/{id}").build(ownerId)).build();
	}

	@GET
	@Path("/{ownerId}")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showOwner(@PathParam("ownerId") int ownerId) {
		Owner owner = owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new jakarta.ws.rs.NotFoundException("Owner not found"));
		return ownerDetailsTemplate.data("owner", owner);
	}
}
