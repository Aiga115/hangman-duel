package hangman.rule;

/** True when both conditions are true. */
public class And implements Condition {
    private final Condition left;
    private final Condition right;

    public And(Condition left, Condition right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean test(GameContext context) {
        return left.test(context) && right.test(context);
    }

    @Override
    public String describe() {
        return "(" + left.describe() + " AND " + right.describe() + ")";
    }

    @Override
    public String toCode() {
        return "AND " + left.toCode() + " " + right.toCode();
    }
}
