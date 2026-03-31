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
import java.util.List;
import java.util.stream.IntStream;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.panache.common.Page;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Wick Dynex
 */
@Path("/owners")
@ApplicationScoped
@Produces(MediaType.TEXT_HTML)
class OwnerController {

	@Inject
	@Location("owners/createOrUpdateOwnerForm")
	Template createOrUpdateOwnerForm;

	@Inject
	@Location("owners/findOwners")
	Template findOwners;

	@Inject
	@Location("owners/ownersList")
	Template ownersList;

	@Inject
	@Location("owners/ownerDetails")
	Template ownerDetails;

	private final OwnerRepository owners;

	@Inject
	public OwnerController(OwnerRepository owners) {
		this.owners = owners;
	}

	@GET
	@Path("/new")
	public TemplateInstance initCreationForm() {
		return createOrUpdateOwnerForm.data("owner", new Owner());
	}

	@POST
	@Path("/new")
	@Transactional
	public Response processCreationForm(@BeanParam @Valid Owner owner) {
		this.owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
	}

	@GET
	@Path("/find")
	public TemplateInstance initFindForm() {
		return findOwners.data("owner", new Owner());
	}

	@GET
	@Path("")
	public Response processFindForm(@QueryParam("page") @DefaultValue("1") int page, @BeanParam Owner owner) {
		// allow parameterless GET request for /owners to return all records
		String lastName = owner.getLastName();
		if (lastName == null) {
			lastName = ""; // empty string signifies broadest possible search
		}

		// find owners by last name
		int pageSize = 5;
		Page panachePage = Page.of(page - 1, pageSize);
		// This assumes a method in OwnerRepository that supports Panache paging and returns
		// a PanacheQuery.
		// For example: owners.find("lastName like ?1", lastName + "%").page(page)
		PanacheQuery<Owner> ownersQuery = owners.findByLastNameStartingWith(lastName);
		ownersQuery.page(panachePage);
		long ownersCount = ownersQuery.count();

		if (ownersCount == 0) {
			// no owners found, return find form
			return Response.ok(findOwners.data("owner", owner)).build();
		}

		List<Owner> ownersList = ownersQuery.list();

		if (ownersCount == 1) {
			// 1 owner found
			Owner foundOwner = ownersList.get(0);
			return Response.seeOther(URI.create("/owners/" + foundOwner.getId())).build();
		}

		// multiple owners found
		long totalPages = ownersQuery.pageCount();
		List<Integer> pageNumbers = IntStream.rangeClosed(1, (int) totalPages).boxed().toList();
		TemplateInstance template = this.ownersList.data("currentPage", page)
			.data("totalPages", totalPages)
			.data("pageNumbers", pageNumbers)
			.data("totalItems", ownersCount)
			.data("listOwners", ownersList)
			.data("owner", owner);
		return Response.ok(template).build();
	}

	@GET
	@Path("/{ownerId}/edit")
	public TemplateInstance initUpdateOwnerForm(@PathParam("ownerId") int ownerId) {
		Owner owner = this.owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException("Owner not found with id: " + ownerId
					+ ". Please ensure the ID is correct " + "and the owner exists in the database."));
		return createOrUpdateOwnerForm.data("owner", owner);
	}

	@POST
	@Path("/{ownerId}/edit")
	@Transactional
	public Response processUpdateOwnerForm(@PathParam("ownerId") int ownerId, @BeanParam @Valid Owner owner) {
		owner.setId(ownerId);
		this.owners.persist(owner);
		return Response.seeOther(URI.create("/owners/" + owner.getId())).build();
	}

	/**
	 * Custom handler for displaying an owner.
	 * @param ownerId the ID of the owner to display
	 * @return a TemplateInstance with the model attributes for the view
	 */
	@GET
	@Path("/{ownerId}")
	public TemplateInstance showOwner(@PathParam("ownerId") int ownerId) {
		Owner owner = this.owners.findByIdOptional(ownerId)
			.orElseThrow(() -> new IllegalArgumentException(
					"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
		return ownerDetails.data("owner", owner);
	}

}