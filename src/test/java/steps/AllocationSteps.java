package steps;

import cepes.itacademy.sarc.domain.*;
import cepes.itacademy.sarc.exception.BusinessRuleException;
import cepes.itacademy.sarc.repository.*;
import cepes.itacademy.sarc.service.AllocationService;
import io.cucumber.java.en.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class AllocationSteps {

    private CollaboratorRepository collaboratorRepo;
    private ResourceRepository resourceRepo;
    private AllocationRepository allocationRepo;

    private AllocationService allocationService;

    private Collaborator currentCollaborator;
    private Resource currentResource;
    private LocalDate allocationDate;
    private Allocation confirmedAllocation;
    private Exception exceptionTriggered;

    @Given("that resources and collaborators are registered in the system")
    public void that_resources_and_collaborators_are_registered_in_the_system() {
        collaboratorRepo = new InMemoryCollaboratorRepository();
        resourceRepo = new InMemoryResourceRepository();
        allocationRepo = new InMemoryAllocationRepository();

        allocationService = new AllocationService(allocationRepo);
        currentCollaborator = null;
        currentResource = null;
        allocationDate = null;
        confirmedAllocation = null;
        exceptionTriggered = null;
    }

    @Given("that the collaborator {string} wants to allocate the notebook {string}")
    public void that_the_collaborator_wants_to_allocate_the_notebook(String collaboratorId, String resourceId) {
        selectCollaboratorAndResource(collaboratorId, resourceId);
    }

    @Given("that the collaborator {string} wants to allocate the room {string}")
    public void that_the_collaborator_wants_to_allocate_the_room(String collaboratorId, String resourceId) {
        selectCollaboratorAndResource(collaboratorId, resourceId);
    }

    @Given("that the collaborator {string} wants to allocate the lab {string}")
    public void that_the_collaborator_wants_to_allocate_the_lab(String collaboratorId, String resourceId) {
        selectCollaboratorAndResource(collaboratorId, resourceId);
    }

    @Given("that the collaborator {string} already reserved the notebook {string} for {string}")
    public void that_the_collaborator_already_reserved_the_notebook_for(String collaboratorId, String resourceId, String date) {
        reserveExistingAllocation(collaboratorId, resourceId, date);
    }

    @Given("that the collaborator {string} already reserved the room {string} for {string}")
    public void that_the_collaborator_already_reserved_the_room_for(String collaboratorId, String resourceId, String date) {
        reserveExistingAllocation(collaboratorId, resourceId, date);
    }

    @Given("that the collaborator {string} already reserved the lab {string} for {string}")
    public void that_the_collaborator_already_reserved_the_lab_for(String collaboratorId, String resourceId, String date) {
        reserveExistingAllocation(collaboratorId, resourceId, date);
    }

    @Given("that the collaborator {string} wants to allocate the same notebook")
    public void that_the_collaborator_wants_to_allocate_the_same_notebook(String collaboratorId) {
        currentCollaborator = collaboratorRepo.findById(collaboratorId).orElseThrow();
        if (currentResource == null) {
            throw new IllegalStateException("A resource should already be selected before reusing it.");
        }
    }

    @Given("the collaborator {string} wants to allocate the same notebook")
    public void the_collaborator_wants_to_allocate_the_same_notebook_without_that(String collaboratorId) {
        that_the_collaborator_wants_to_allocate_the_same_notebook(collaboratorId);
    }

    @Given("they also want to allocate the notebook {string}")
    public void they_also_want_to_allocate_the_notebook(String resourceId) {
        if (currentCollaborator == null) {
            throw new IllegalStateException("A collaborator should already be selected before allocating another resource.");
        }
        currentResource = resourceRepo.findById(resourceId).orElseThrow();
    }

    @Given("they also want to allocate the room {string}")
    public void they_also_want_to_allocate_the_room(String resourceId) {
        if (currentCollaborator == null) {
            throw new IllegalStateException("A collaborator should already be selected before allocating another resource.");
        }
        currentResource = resourceRepo.findById(resourceId).orElseThrow();
    }

    @Given("they also want to allocate the lab {string}")
    public void they_also_want_to_allocate_the_lab(String resourceId) {
        if (currentCollaborator == null) {
            throw new IllegalStateException("A collaborator should already be selected before allocating another resource.");
        }
        currentResource = resourceRepo.findById(resourceId).orElseThrow();
    }

    @When("they request the reservation for the date {string}")
    public void they_request_the_reservation_for_the_date(String date) {
        allocationDate = LocalDate.parse(date);

        try {
            confirmedAllocation = allocationService.allocateResource(currentCollaborator, currentResource, allocationDate);
        } catch (Exception e) {
            exceptionTriggered = e;
        }
    }

    @Then("the system should successfully confirm the allocation")
    public void the_system_should_successfully_confirm_the_allocation() {
        assertNotNull(confirmedAllocation, "A alocação deveria ter sido confirmada.");
        assertNull(exceptionTriggered, "Nenhuma exceção deveria ter sido lançada.");
    }

    @Then("the system should reject the allocation with a business rule error")
    public void the_system_should_reject_the_allocation_with_a_business_rule_error() {
        assertNull(confirmedAllocation, "A alocação não deveria ter sido confirmada.");
        assertNotNull(exceptionTriggered, "Uma exceção de regra de negócio deveria ter sido lançada.");
        assertInstanceOf(BusinessRuleException.class, exceptionTriggered,
                "A exceção deveria ser do tipo BusinessRuleException.");
    }

    private void selectCollaboratorAndResource(String collaboratorId, String resourceId) {
        currentCollaborator = collaboratorRepo.findById(collaboratorId).orElseThrow();
        currentResource = resourceRepo.findById(resourceId).orElseThrow();
    }

    private void reserveExistingAllocation(String collaboratorId, String resourceId, String date) {
        selectCollaboratorAndResource(collaboratorId, resourceId);
        allocationDate = LocalDate.parse(date);
        allocationService.allocateResource(currentCollaborator, currentResource, allocationDate);
        confirmedAllocation = null;
        exceptionTriggered = null;
    }
}
