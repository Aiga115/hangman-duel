package hangman.rule;

/** The IF part of a rule. Small conditions combine into bigger ones. */
public interface Condition {
    boolean test(GameContext context);

    String describe();
}
