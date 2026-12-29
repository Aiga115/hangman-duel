package hangman.mode;

import hangman.model.HangmanState;
import hangman.player.Player;

/**
 * The parts of the duel that change from mode to mode. The methods here are
 * the normal behaviour; each mode overrides only what is different.
 */
public abstract class GameMode {
    public abstract String getDescription();

    /** Hangman pieces that eliminate a player. */
    public int getMaxWrong() {
        return HangmanState.DEFAULT_MAX_WRONG;
    }

    /** Did the player take too long to answer? */
    public boolean isTooLate(double seconds) {
        return false;
    }

    /** Called when a player solves a question. */
    public void onQuestionSolved(Player player) {
    }
}
