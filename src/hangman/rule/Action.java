package hangman.rule;

/** One thing a rule does: a THEN part. */
public interface Action {
    void execute(GameContext context);

    String describe();
}
