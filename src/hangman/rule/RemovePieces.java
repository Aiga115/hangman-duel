package hangman.rule;

import hangman.exceptions.InvalidRuleException;

/** Pieces are taken off the player's hangman. */
public class RemovePieces extends AmountAction {
    public RemovePieces(int amount) throws InvalidRuleException {
        super(amount);
    }

    @Override
    public void execute(GameContext context) {
        context.getPlayer().heal(getAmount());
    }

    @Override
    public String describe() {
        return "remove " + getAmount() + " hangman piece(s)";
    }

    @Override
    public String toCode() {
        return "REMOVE_PIECES " + getAmount();
    }
}
