package hangman.rule;

/** How a fact is compared with the player's number. */
public enum Operator {
    LESS("<") {
        @Override
        public boolean compare(double left, double right) {
            return left < right;
        }
    },
    EQUAL("=") {
        @Override
        public boolean compare(double left, double right) {
            return left == right;
        }
    },
    GREATER(">") {
        @Override
        public boolean compare(double left, double right) {
            return left > right;
        }
    };

    private final String symbol;

    Operator(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() {
        return symbol;
    }

    public abstract boolean compare(double left, double right);
}
