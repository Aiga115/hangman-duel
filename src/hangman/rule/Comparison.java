package hangman.rule;

/** For example: streak > 2. */
public class Comparison implements Condition {
    private final Fact fact;
    private final Operator operator;
    private final int value;

    public Comparison(Fact fact, Operator operator, int value) {
        this.fact = fact;
        this.operator = operator;
        this.value = value;
    }

    @Override
    public boolean test(GameContext context) {
        return operator.compare(fact.read(context), value);
    }

    @Override
    public String describe() {
        return fact.getLabel() + " " + operator.getSymbol() + " " + value;
    }

    @Override
    public String toCode() {
        return "COMPARE " + fact.name() + " " + operator.name() + " " + value;
    }
}
