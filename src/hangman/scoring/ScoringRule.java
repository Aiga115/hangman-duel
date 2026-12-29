package hangman.scoring;

/** Decides how many points one answer is worth. */
public interface ScoringRule {
    /**
     * @param correct was the answer right?
     * @param streak  correct answers in a row, counting this one (0 if wrong)
     */
    int pointsFor(boolean correct, int streak);
}
