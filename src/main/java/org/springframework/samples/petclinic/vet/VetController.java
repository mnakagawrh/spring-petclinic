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
package org.springframework.samples.petclinic.vet;

import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import java.util.stream.IntStream;

/**
 * @author Juergen Hoeller
 * @author Mark Fisher
 * @author Ken Krebs
 * @author Arjen Poutsma
 */
@Path("/vets")
@ApplicationScoped
class VetController {

	private final VetRepository vetRepository;

	@Inject
	@Location("vets/vetList")
	Template vetListTemplate;

	@Inject
	public VetController(VetRepository vetRepository) {
		this.vetRepository = vetRepository;
	}

	@GET
	@Path(".html")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showVetList(@QueryParam("page") @DefaultValue("1") int page) {
		// Here we are returning an object of type 'Vets' rather than a collection of Vet
		// objects so it is simpler for Object-Xml mapping
		int pageSize = 5;
		PanacheQuery<Vet> paginatedQuery = vetRepository.findAll().page(page - 1, pageSize);
		List<Vet> listVets = paginatedQuery.list();
		int totalPages = (int) paginatedQuery.pageCount();
		List<Integer> pageNumbers = totalPages > 0
				? IntStream.rangeClosed(1, totalPages).boxed().toList()
				: List.of();

		return vetListTemplate.data("currentPage", page)
			.data("totalPages", totalPages)
			.data("pageNumbers", pageNumbers)
			.data("totalItems", paginatedQuery.count())
			.data("listVets", listVets);
	}

	@GET
	@Produces(MediaType.APPLICATION_JSON)
	public Vets showResourcesVetList() {
		// Here we are returning an object of type 'Vets' rather than a collection of Vet
		// objects so it is simpler for JSon/Object mapping
		Vets vets = new Vets();
		vets.getVetList().addAll(this.vetRepository.findAll().list());
		return vets;
	}

}