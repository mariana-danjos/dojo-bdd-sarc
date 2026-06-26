package cepes.itacademy.sarc.exception;

import cepes.itacademy.sarc.domain.Resource;

import java.time.LocalDate;

public class ResourceAlreadyAllocatedException extends BusinessRuleException {
    public ResourceAlreadyAllocatedException(Resource resource, LocalDate date) {
        super("The resource '" + resource.getId() + "' is already allocated for " + date + ".");
    }
}
