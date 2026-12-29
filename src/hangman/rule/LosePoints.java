package hangman.rule;

import hangman.exceptions.InvalidRuleException;

/** The player loses points. */
public class LosePoints extends AmountAction {
    public LosePoints(int amount) throws InvalidRuleException {
        super(amount);
    }

    @Override
    public void execute(GameContext context) {
        context.getPlayer().addPoints(-getAmount());
    }

    @Override
    public String describe() {
        return "lose " + getAmount() + " points";
    }

    @Override
    public String toCode() {
        return "LOSE_POINTS " + getAmount();
    }
}
