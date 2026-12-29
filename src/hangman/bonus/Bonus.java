package hangman.bonus;

import hangman.model.Question;
import hangman.player.Player;

/** A one-time help a player can use before answering. */
public abstract class Bonus {
    private final String name;

    protected Bonus(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Most bonuses fit every question; a subclass may be stricter. */
    public boolean canUse(Question question) {
        return true;
    }

    public abstract void apply(Player player, Question question);
}
