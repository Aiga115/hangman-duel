package hangman.rule;

import hangman.exceptions.InvalidRuleException;

/** Common part of the actions that need a positive number. */
public abstract class AmountAction implements Action {
    private final int amount;

    protected AmountAction(int amount) throws InvalidRuleException {
        if (amount <= 0 || amount > 1000) {
            throw new InvalidRuleException("The amount must be from 1 to 1000");
        }
        this.amount = amount;
    }

    protected int getAmount() {
        return amount;
    }
}
