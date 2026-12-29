package hangman.rule;

import hangman.model.Hintable;

/** Gives a free hint, if the question can give one. */
public class RevealHint implements Action {
    @Override
    public void execute(GameContext context) {
        if (context.getQuestion() instanceof Hintable hintable) {
            hintable.giveHint();
        }
    }

    @Override
    public String describe() {
        return "give a hint";
    }

    @Override
    public String toCode() {
        return "HINT";
    }
}
