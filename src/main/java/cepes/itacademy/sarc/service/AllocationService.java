package cepes.itacademy.sarc.service;

import cepes.itacademy.sarc.domain.*;
import cepes.itacademy.sarc.exception.InvalidResourceCombinationException;
import cepes.itacademy.sarc.exception.LabCannotBeCombinedException;
import cepes.itacademy.sarc.exception.ResourceAlreadyAllocatedException;
import cepes.itacademy.sarc.repository.AllocationRepository;

import java.time.LocalDate;
import java.util.List;

public class AllocationService {
    private final AllocationRepository repository;

    public AllocationService(AllocationRepository repository) {
        this.repository = repository;
    }

    public Allocation allocateResource(Collaborator collaborator, Resource resource, LocalDate date) {
        
        if (repository.existsByResourceAndDate(resource, date)) {
            throw new ResourceAlreadyAllocatedException(resource, date);
        }

        List<Allocation> existingAllocations = repository.findByCollaboratorIdAndDate(collaborator, date);

        if (!existingAllocations.isEmpty()) {
            boolean newResourceIsLab = resource instanceof Lab;
            boolean anyExistingIsLab = existingAllocations.stream()
                    .anyMatch(allocation -> allocation.getResource() instanceof Lab);

           
            if (newResourceIsLab || anyExistingIsLab) {
                throw new LabCannotBeCombinedException();
            }
           
            boolean validNotebookRoomCombination = existingAllocations.size() == 1
                    && isNotebookAndRoom(existingAllocations.get(0).getResource(), resource);

            if (!validNotebookRoomCombination) {
                throw new InvalidResourceCombinationException();
            }
        }

        Allocation newAllocation = new Allocation(collaborator, resource, date);
        repository.saveAllocation(newAllocation);
        return newAllocation;
    }

    private boolean isNotebookAndRoom(Resource existing, Resource incoming) {
        return (existing instanceof Notebook && incoming instanceof Room)
                || (existing instanceof Room && incoming instanceof Notebook);
    }
}
