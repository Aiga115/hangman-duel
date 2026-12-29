package hangman.rule;

import hangman.model.Question;
import hangman.player.Player;

/** Everything a condition may look at and an action may change. */
public class GameContext {
    private final Player player;
    private final Player opponent;
    private final Question question;
    private final double seconds;

    public GameContext(Player player, Player opponent, Question question, double seconds) {
        this.player = player;
        this.opponent = opponent;
        this.question = question;
        this.seconds = seconds;
    }

    public Player getPlayer() {
        return player;
    }

    public Player getOpponent() {
        return opponent;
    }

    public Question getQuestion() {
        return question;
    }

    public double getSeconds() {
        return seconds;
    }
}
