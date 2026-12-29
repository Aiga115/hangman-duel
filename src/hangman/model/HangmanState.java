package hangman.model;

/** Tracks wrong guesses */
public class HangmanState {
    public static final int DEFAULT_MAX_WRONG = 6;

    private final int maxWrong;
    private int wrongCount;

    public HangmanState() {
        this(DEFAULT_MAX_WRONG);
    }

    public HangmanState(int maxWrong) {
        if (maxWrong <= 0) {
            throw new IllegalArgumentException("maxWrong must be positive");
        }
        this.maxWrong = maxWrong;
    }

    public void addWrong() {           // overloaded: one piece
        addWrong(1);
    }

    public void addWrong(int pieces) { // overloaded: several pieces
        if (pieces <= 0) {
            throw new IllegalArgumentException("pieces must be positive");
        }
        wrongCount = Math.min(wrongCount + pieces, maxWrong);
    }

    /** Takes pieces off the drawing; never goes below zero. */
    public void removeWrong(int pieces) {
        if (pieces <= 0) {
            throw new IllegalArgumentException("pieces must be positive");
        }
        wrongCount = Math.max(wrongCount - pieces, 0);
    }

    public boolean isDefeated() {
        return wrongCount >= maxWrong;
    }

    public int getWrongCount() {
        return wrongCount;
    }

    public int getMaxWrong() {
        return maxWrong;
    }
}
