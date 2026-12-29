package hangman.rule;

import hangman.exceptions.InvalidRuleException;

/** The player wins points. */
public class AddPoints extends AmountAction {
    public AddPoints(int amount) throws InvalidRuleException {
        super(amount);
    }

    @Override
    public void execute(GameContext context) {
        context.getPlayer().addPoints(getAmount());
    }

    @Override
    public String describe() {
        return "add " + getAmount() + " points";
    }

    @Override
    public String toCode() {
        return "ADD_POINTS " + getAmount();
    }
}
