package hangman.player;

import hangman.model.HangmanState;

/** A person at the keyboard. */
public class HumanPlayer extends AbstractPlayer {
    public HumanPlayer(String name) {
        this(name, HangmanState.DEFAULT_MAX_WRONG);
    }

    public HumanPlayer(String name, int maxWrong) {
        super(name, maxWrong);
    }
}
