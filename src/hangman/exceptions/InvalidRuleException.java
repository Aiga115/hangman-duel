package hangman.exceptions;

/** Thrown when the parts a player chose do not make a usable rule. */
public class InvalidRuleException extends Exception {
    public InvalidRuleException(String message) {
        super(message);
    }
}
