package hangman.rule;

/** Turns a condition around. */
public class Not implements Condition {
    private final Condition inner;

    public Not(Condition inner) {
        this.inner = inner;
    }

    @Override
    public boolean test(GameContext context) {
        return !inner.test(context);
    }

    @Override
    public String describe() {
        return "NOT " + inner.describe();
    }

    @Override
    public String toCode() {
        return "NOT " + inner.toCode();
    }
}
