package hangman.bonus;

import hangman.model.Hintable;
import hangman.model.Question;
import hangman.player.Player;

/** Reveals a letter, or crosses out a wrong option. */
public class HintBonus extends Bonus {
    public HintBonus() {
        super("Hint: reveal a letter or remove a wrong option");
    }

    @Override
    public boolean canUse(Question question) {
        return question instanceof Hintable hintable && hintable.canHint();
    }

    @Override
    public void apply(Player player, Question question) {
        if (question instanceof Hintable hintable) {
            hintable.giveHint();
        }
    }
}
