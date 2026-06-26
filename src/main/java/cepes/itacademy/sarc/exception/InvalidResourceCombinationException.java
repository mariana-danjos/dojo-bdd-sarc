package cepes.itacademy.sarc.exception;

public class InvalidResourceCombinationException extends BusinessRuleException {
    public InvalidResourceCombinationException() {
        super("The only allowed double combination on the same day is notebook + room.");
    }
}
