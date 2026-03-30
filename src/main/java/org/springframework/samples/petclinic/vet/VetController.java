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

/**
 * Vet list HTML and JSON endpoints.
 */
@ApplicationScoped
@Path("/")
class VetController {

	private final VetRepository vetRepository;

	@Inject
	@Location("vets/vetList.html")
	Template vetListTemplate;

	@Inject
	public VetController(VetRepository vetRepository) {
		this.vetRepository = vetRepository;
	}

	@GET
	@Path("vets.html")
	@Produces(MediaType.TEXT_HTML)
	public TemplateInstance showVetList(@QueryParam("page") @DefaultValue("1") int page) {
		int pageSize = 5;
		List<Vet> all = vetRepository.findAllCached();
		int total = all.size();
		int totalPages = total == 0 ? 1 : (int) Math.ceil((double) total / pageSize);
		int pageIndex = Math.min(Math.max(page, 1), totalPages);
		int from = (pageIndex - 1) * pageSize;
		int to = Math.min(from + pageSize, total);
		List<Vet> pageList = from >= total ? List.of() : all.subList(from, to);
		return vetListTemplate.data("listVets", pageList)
			.data("currentPage", pageIndex)
			.data("totalPages", totalPages)
			.data("totalItems", total);
	}

	@GET
	@Path("vets")
	@Produces(MediaType.APPLICATION_JSON)
	public Vets showResourcesVetList() {
		Vets vets = new Vets();
		vets.getVetList().addAll(vetRepository.findAllCached());
		return vets;
	}
}
