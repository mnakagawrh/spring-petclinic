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

import jakarta.ws.rs.Path;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.QueryParam;
import io.quarkus.qute.Template;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.qute.TemplateInstance;

import java.util.List;

import io.quarkus.panache.common.Page;

/**
 * @author Juergen Hoeller
 * @author Mark Fisher
 * @author Ken Krebs
 * @author Arjen Poutsma
 */
@ApplicationScoped
@Path("/vets")
class VetController {

    private final VetRepository vetRepository;

    public VetController(VetRepository vetRepository) {
        this.vetRepository = vetRepository;
    }

    @GET
    @Path("/vets.html")
    public TemplateInstance showVetList(@QueryParam int page, @Inject Template template) {
        Vets vets = new Vets();
        Page<Vet> paginated = findPaginated(page);
        template.data("listVets", paginated.getContent())
               .data("currentPage", page)
               .data("totalPages", paginated.getTotalPages())
               .data("totalItems", paginated.getTotalElements());
        return template.instance();
    }

    @GET
    @Path("/vets")
    public Vets showResourcesVetList() {
        Vets vets = new Vets();
        vets.getVetList().addAll(vetRepository.findAll());
        return vets;
    }

    private Page<Vet> findPaginated(int page) {
        int pageSize = 5;
        return vetRepository.findAll(Page.of(page - 1, pageSize));
    }

    private String addPaginationModel(int page, Page<Vet> paginated, Model model) {
        List<Vet> listVets = paginated.getContent();
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", paginated.getTotalPages());
        model.addAttribute("totalItems", paginated.getTotalElements());
        model.addAttribute("listVets", listVets);
        return "vets/vetList";
    }
}