package hangman.scoring;

/** A fixed reward for a right answer and a fixed penalty for a wrong one. */
public class ClassicScoring implements ScoringRule {
    private static final int REWARD = 10;
    private static final int PENALTY = 2;

    @Override
    public int pointsFor(boolean correct, int streak) {
        return correct ? REWARD : -PENALTY;
    }
}
