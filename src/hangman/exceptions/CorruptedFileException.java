package hangman.exceptions;

/** Thrown when a saved file does not contain what it should. */
public class CorruptedFileException extends Exception {
    public CorruptedFileException(String message) {
        super(message);
    }

    /** Keeps the original error as the cause. */
    public CorruptedFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
