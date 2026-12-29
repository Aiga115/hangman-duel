package hangman.rule;

import hangman.exceptions.InvalidRuleException;

import java.util.List;

/** Ready-made rule books, built from the same parts a player uses. */
public final class StarterRules {
    private StarterRules() {
    }

    public static RuleBook classic() {
        try {
            RuleBook book = new RuleBook();
            book.add(new Rule(Trigger.CORRECT_ANSWER, new Always(), List.of(new AddPoints(10))));
            book.add(new Rule(Trigger.WRONG_ANSWER, new Always(), List.of(new LosePoints(2))));
            return book;
        } catch (InvalidRuleException e) {
            throw new IllegalStateException("A starter rule is wrong", e);
        }
    }

    public static RuleBook streak() {
        try {
            RuleBook book = new RuleBook();
            book.add(new Rule(Trigger.CORRECT_ANSWER, new Always(), List.of(new AddPoints(10))));
            book.add(new Rule(Trigger.CORRECT_ANSWER,
                    new Comparison(Fact.STREAK, Operator.GREATER, 1), List.of(new AddPoints(5))));
            book.add(new Rule(Trigger.CORRECT_ANSWER,
                    new Comparison(Fact.STREAK, Operator.GREATER, 2), List.of(new AddPoints(10))));
            return book;
        } catch (InvalidRuleException e) {
            throw new IllegalStateException("A starter rule is wrong", e);
        }
    }
}
