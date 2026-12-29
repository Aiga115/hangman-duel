package hangman.player;

/** What the duel needs from any player, human now and computer later. */
public interface Player {
    String getName();

    int getScore();

    /** Correct answers in a row. */
    int getStreak();

    int getWrongCount();

    int getMaxWrong();

    boolean isDefeated();

    void recordCorrect();

    /** Adds hangman pieces and ends the streak. */
    void recordWrong(int pieces);

    /** Adds points (may be negative). The score never goes below zero. */
    void addPoints(int points);
}
