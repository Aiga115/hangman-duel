package hangman.rule;

/** True when at least one condition is true. */
public class Or implements Condition {
    private final Condition left;
    private final Condition right;

    public Or(Condition left, Condition right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean test(GameContext context) {
        return left.test(context) || right.test(context);
    }

    @Override
    public String describe() {
        return "(" + left.describe() + " OR " + right.describe() + ")";
    }

    @Override
    public String toCode() {
        return "OR " + left.toCode() + " " + right.toCode();
    }
}
