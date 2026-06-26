package cepes.itacademy.sarc.exception;

public class LabCannotBeCombinedException extends BusinessRuleException {
    public LabCannotBeCombinedException() {
        super("A lab cannot be combined with any other resource on the same day.");
    }
}
