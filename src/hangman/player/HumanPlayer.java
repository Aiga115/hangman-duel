package hangman.player;

import hangman.model.HangmanState;

/** A person playing: a name, a score, a streak and an own hangman drawing. */
public class HumanPlayer implements Player {
    private final String name;
    private final HangmanState hangman = new HangmanState();
    private int score;
    private int streak;

    public HumanPlayer(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        this.name = name.trim();
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getScore() {
        return score;
    }

    @Override
    public int getStreak() {
        return streak;
    }

    @Override
    public int getWrongCount() {
        return hangman.getWrongCount();
    }

    @Override
    public int getMaxWrong() {
        return hangman.getMaxWrong();
    }

    @Override
    public boolean isDefeated() {
        return hangman.isDefeated();
    }

    @Override
    public void recordCorrect() {
        streak++;
    }

    @Override
    public void recordWrong(int pieces) {
        hangman.addWrong(pieces);
        streak = 0;
    }

    @Override
    public void addPoints(int points) {
        score = Math.max(0, score + points);
    }
}
