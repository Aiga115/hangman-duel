package hangman.rule;

import hangman.exceptions.InvalidRuleException;

/** Penalty: pieces are added to the player's hangman. */
public class AddPieces extends AmountAction {
    public AddPieces(int amount) throws InvalidRuleException {
        super(amount);
    }

    @Override
    public void execute(GameContext context) {
        context.getPlayer().recordWrong(getAmount());
    }

    @Override
    public String describe() {
        return "add " + getAmount() + " hangman piece(s)";
    }

    @Override
    public String toCode() {
        return "ADD_PIECES " + getAmount();
    }
}
