package hangman.player;

import hangman.bonus.Bonus;
import hangman.model.Question;

import java.util.List;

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

    /** Takes pieces off the hangman drawing. */
    void heal(int pieces);

    /** Points won are doubled until the next right answer is finished. */
    void doubleNextPoints();

    void endDoublePoints();

    void addBonus(Bonus bonus);

    /** The bonuses not used yet. */
    List<Bonus> getBonuses();

    /** Uses the bonus at this position. Returns false if it does not fit the question. */
    boolean useBonus(int index, Question question);
}
