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

import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import io.quarkus.cep.javaee.servlets.controllers.ApplicationController;
import io.quarkus.cep.javaee.servlets.controllers.Controller;
import io.quarkus.cep.javaee.servlets.controllers.views.MvcView;

import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.PetTypeRepository;

@ApplicationPath("/owners/{ownerId}")
class PetController implements ApplicationController {

    private static final String VIEWS_PETS_CREATE_OR_UPDATE_FORM = "pets/createOrUpdatePetForm";

    private final OwnerRepository owners;
    private final PetTypeRepository types;

    public PetController(OwnerRepository owners, PetTypeRepository types) {
        this.owners = owners;
        this.types = types;
    }

    @Inject
    @ModelAttribute("types")
    public Collection<PetType> populatePetTypes() {
        return this.types.findPetTypes();
    }

    @Inject
    @ModelAttribute("owner")
    public Owner findOwner(@PathParam("ownerId") int ownerId) {
        Optional<Owner> optionalOwner = this.owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
        return owner;
    }

    @Inject
    @ModelAttribute("pet")
    public Pet findPet(@PathParam("ownerId") int ownerId,
            @PathParam(name = "petId", required = false) Integer petId) {

        if (petId == null) {
            return new Pet();
        }

        Optional<Owner> optionalOwner = this.owners.findById(ownerId);
        Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
                "Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));
        return owner.getPet(petId);
    }

    @InitBinder("owner")
    public void initOwnerBinder(WebDataBinder dataBinder) {
        dataBinder.setDisallowedFields("id");
    }

    @InitBinder("pet")
    public void initPetBinder(WebDataBinder dataBinder) {
        dataBinder.setValidator(new PetValidator());
    }

    @Route(path="/pets/new", methods = GET)
    public MvcView initCreationForm(Owner owner) {
        Pet pet = new Pet();
        owner.addPet(pet);
        return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
    }

    @Route(path="/pets/new", methods = POST)
    public RedirectView processCreationForm(Owner owner, @Valid Pet pet, BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (StringUtils.hasText(pet.getName()) && pet.isNew() && owner.getPet(pet.getName(), true) != null) {
            result.rejectValue("name", "duplicate", "already exists");
        }

        LocalDate currentDate = LocalDate.now();
        if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
            result.rejectValue("birthDate", "typeMismatch.birthDate");
        }

        if (result.hasErrors()) {
            return new RedirectView(VIEWS_PETS_CREATE_OR_UPDATE_FORM);
        }

        owner.addPet(pet);
        this.owners.save(owner);
        redirectAttributes.addFlashAttribute("message", "New Pet has been Added");
        return new RedirectView("/owners/{ownerId}");
    }

    @Route(path="/pets/{petId}/edit", methods = GET)
    public MvcView initUpdateForm() {
        return VIEWS_PETS_CREATE_OR_UPDATE_FORM;
    }

    @Route(path="/pets/{petId}/edit", methods = POST)
    public RedirectView processUpdateForm(Owner owner, @Valid Pet pet, BindingResult result,
            RedirectAttributes redirectAttributes) {

        String petName = pet.getName();

        // checking if the pet name already exists for the owner
        if (StringUtils.hasText(petName)) {
            Pet existingPet = owner.getPet(petName, false);
            if (existingPet != null && !Objects.equals(existingPet.getId(), pet.getId())) {
                result.rejectValue("name", "duplicate", "already exists");
            }
        }

        LocalDate currentDate = LocalDate.now();
        if (pet.getBirthDate() != null && pet.getBirthDate().isAfter(currentDate)) {
            result.rejectValue("birthDate", "typeMismatch.birthDate");
        }

        if (result.hasErrors()) {
            return new RedirectView(VIEWS_PETS_CREATE_OR_UPDATE_FORM);
        }

        updatePetDetails(owner, pet);
        redirectAttributes.addFlashAttribute("message", "Pet details has been edited");
        return new RedirectView("/owners/{ownerId}");
    }

    private void updatePetDetails(Owner owner, Pet pet) {
        Integer id = pet.getId();
        Assert.state(id != null, "'pet.getId()' must not be null");
        Pet existingPet = owner.getPet(id);
        if (existingPet != null) {
            // Update existing pet's properties
            existingPet.setName(pet.getName());
            existingPet.setBirthDate(pet.getBirthDate());
            existingPet.setType(pet.getType());
        } else {
            owner.addPet(pet);
        }
        this.owners.save(owner);
    }
}