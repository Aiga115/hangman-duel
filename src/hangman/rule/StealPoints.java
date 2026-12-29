package hangman.rule;

import hangman.exceptions.InvalidRuleException;

/** Points move from the opponent to the player. */
public class StealPoints extends AmountAction {
    public StealPoints(int amount) throws InvalidRuleException {
        super(amount);
    }

    @Override
    public void execute(GameContext context) {
        int taken = Math.min(getAmount(), context.getOpponent().getScore());
        context.getOpponent().addPoints(-taken);
        context.getPlayer().addPoints(taken);
    }

    @Override
    public String describe() {
        return "steal " + getAmount() + " points from the opponent";
    }

    @Override
    public String toCode() {
        return "STEAL_POINTS " + getAmount();
    }
}
