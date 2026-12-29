package hangman.scoring;

/** Each right answer in a row is worth 5 points more than the one before. */
public class StreakScoring implements ScoringRule {
    private static final int BASE = 10;
    private static final int STEP = 5;

    @Override
    public int pointsFor(boolean correct, int streak) {
        return correct ? BASE + STEP * (streak - 1) : 0;
    }
}
