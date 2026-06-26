package steps;

import cepes.itacademy.sarc.domain.*;
import cepes.itacademy.sarc.exception.BusinessRuleException;
import cepes.itacademy.sarc.repository.*;
import cepes.itacademy.sarc.service.AllocationService;
import io.cucumber.java.en.*;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class AllocationSteps {
    
    private static final String COLLABORATOR_ID = "10002020";
    private static final String OTHER_COLLABORATOR_ID = "20002026";
    private static final String NOTEBOOK_ID = "CEPES1983";
    private static final String LAB_ID = "411";
    private static final String ROOM_ID = "512";
    private static final LocalDate DATE = LocalDate.of(2026, 6, 12);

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

    @Given("a collaborator wants to allocate an available notebook")
    public void a_collaborator_wants_to_allocate_an_available_notebook() {
        currentCollaborator = findCollaborator(COLLABORATOR_ID);
        currentResource = findResource(NOTEBOOK_ID);
    }

    @Given("a notebook is already reserved for a given day")
    public void a_notebook_is_already_reserved_for_a_given_day() {
        currentResource = findResource(NOTEBOOK_ID);
        allocationDate = DATE;
        allocationService.allocateResource(findCollaborator(COLLABORATOR_ID), currentResource, allocationDate);
    }

    @Given("another collaborator wants to allocate the same notebook")
    public void another_collaborator_wants_to_allocate_the_same_notebook() {
        if (currentResource == null) {
            throw new IllegalStateException("A resource should already be reserved before reusing it.");
        }
        currentCollaborator = findCollaborator(OTHER_COLLABORATOR_ID);
    }

    @Given("a collaborator already reserved a lab for a given day")
    public void a_collaborator_already_reserved_a_lab_for_a_given_day() {
        reserveForDefaultCollaborator(LAB_ID);
    }

    @Given("a collaborator already reserved a notebook for a given day")
    public void a_collaborator_already_reserved_a_notebook_for_a_given_day() {
        reserveForDefaultCollaborator(NOTEBOOK_ID);
    }

    @Given("they also want to allocate a notebook")
    public void they_also_want_to_allocate_a_notebook() {
        selectAdditionalResource(NOTEBOOK_ID);
    }

    @Given("they also want to allocate a lab")
    public void they_also_want_to_allocate_a_lab() {
        selectAdditionalResource(LAB_ID);
    }

    @Given("they also want to allocate a room")
    public void they_also_want_to_allocate_a_room() {
        selectAdditionalResource(ROOM_ID);
    }

    @When("they request the reservation for a given day")
    public void they_request_the_reservation_for_a_given_day() {
        allocationDate = DATE;
        attemptReservation();
    }

    @When("they request the reservation for that same day")
    public void they_request_the_reservation_for_that_same_day() {
        attemptReservation();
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

    private void reserveForDefaultCollaborator(String resourceId) {
        currentCollaborator = findCollaborator(COLLABORATOR_ID);
        allocationDate = DATE;
        allocationService.allocateResource(currentCollaborator, findResource(resourceId), allocationDate);
    }

    private void selectAdditionalResource(String resourceId) {
        if (currentCollaborator == null) {
            throw new IllegalStateException("A collaborator should already be selected before allocating another resource.");
        }
        currentResource = findResource(resourceId);
    }

    private void attemptReservation() {
        try {
            confirmedAllocation = allocationService.allocateResource(currentCollaborator, currentResource, allocationDate);
        } catch (Exception e) {
            exceptionTriggered = e;
        }
    }

    private Collaborator findCollaborator(String collaboratorId) {
        return collaboratorRepo.findById(collaboratorId).orElseThrow();
    }

    private Resource findResource(String resourceId) {
        return resourceRepo.findById(resourceId).orElseThrow();
    }
}
