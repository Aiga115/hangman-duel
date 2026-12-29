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

    public void addWrong() {
        if (!isDefeated()) {
            wrongCount++;
        }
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
