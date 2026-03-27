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
package io.quarkus.samples.petclinic.owner;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationContext;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Application;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import io.quarkus.cep.javaee.servlets.controllers.ApplicationController;
import io.quarkus.cep.javaee.servlets.controllers.Controller;

@ApplicationPath("/owners")
public class OwnerController implements ApplicationController {

    private static final String VIEWS_OWNER_CREATE_OR_UPDATE_FORM = "owners/createOrUpdateOwnerForm";

    private final OwnerRepository owners;

    @Inject
    public OwnerController(OwnerRepository owners) {
        this.owners = owners;
    }

    @Route(path = "/new", methods = GET)
    public String initCreationForm() {
        return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
    }

    @Route(path = "/new", methods = POST)
    public String processCreationForm(@Valid Owner owner, BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "There was an error in creating the owner.");
            return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
        }

        this.owners.save(owner);
        redirectAttributes.addFlashAttribute("message", "New Owner Created");
        return "redirect:/owners/" + owner.getId();
    }

    @Route(path = "/find", methods = GET)
    public String initFindForm() {
        return "owners/findOwners";
    }

    @Route(path = "", methods = GET)
    public String processFindForm(@RequestParam(defaultValue = "1") int page, Owner owner, BindingResult result,
            Model model) {
        String lastName = owner.getLastName();
        if (lastName == null) {
            lastName = "";
        }

        Page<Owner> ownersResults = findPaginatedForOwnersLastName(page, lastName);
        if (ownersResults.isEmpty()) {
            result.rejectValue("lastName", "notFound", "not found");
            return "owners/findOwners";
        }

        if (ownersResults.getTotalElements() == 1) {
            owner = ownersResults.iterator().next();
            return "redirect:/owners/" + owner.getId();
        }

        return addPaginationModel(page, model, ownersResults);
    }

    private String addPaginationModel(int page, Model model, Page<Owner> paginated) {
        List<Owner> listOwners = paginated.getContent();
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", paginated.getTotalPages());
        model.addAttribute("totalItems", paginated.getTotalElements());
        model.addAttribute("listOwners", listOwners);
        return "owners/ownersList";
    }

    private Page<Owner> findPaginatedForOwnersLastName(int page, String lastname) {
        int pageSize = 5;
        Pageable pageable = PageRequest.of(page - 1, pageSize);
        return owners.findByLastNameStartingWith(lastname, pageable);
    }

    @Route(path = "/{ownerId}/edit", methods = GET)
    public String initUpdateOwnerForm() {
        return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
    }

    @Route(path = "/{ownerId}/edit", methods = POST)
    public String processUpdateOwnerForm(@Valid Owner owner, BindingResult result, @PathParam("ownerId") int ownerId,
            RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "There was an error in updating the owner.");
            return VIEWS_OWNER_CREATE_OR_UPDATE_FORM;
        }

        if (!Objects.equals(owner.getId(), ownerId)) {
            result.rejectValue("id", "mismatch", "The owner ID in the form does not match the URL.");
            redirectAttributes.addFlashAttribute("error", "Owner ID mismatch. Please try again.");
            return "redirect:/owners/{ownerId}/edit";
        }

        owner.setId(ownerId);
        this.owners.save(owner);
        redirectAttributes.addFlashAttribute("message", "Owner Values Updated");
        return "redirect:/owners/{ownerId}";
    }

    @Route(path = "/{ownerId}", methods = GET)
    public ModelAndView showOwner(@PathParam("ownerId") int ownerId) {
        ModelAndView mav = new ModelAndView("owners/ownerDetails");
        Optional<Owner> optionalOwner = this.owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
        mav.addObject(owner);
        return mav;
    }
}