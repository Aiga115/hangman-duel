package hangman.rule;

/** For rules with no IF part. */
public class Always implements Condition {
    @Override
    public boolean test(GameContext context) {
        return true;
    }

    @Override
    public String describe() {
        return "always";
    }

    @Override
    public String toCode() {
        return "ALWAYS";
    }
}
