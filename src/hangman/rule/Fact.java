package hangman.rule;

/** A number about the game that a condition can compare. */
public enum Fact {
    STREAK("streak") {
        @Override
        public double read(GameContext context) {
            return context.getPlayer().getStreak();
        }
    },
    PIECES("your hangman pieces") {
        @Override
        public double read(GameContext context) {
            return context.getPlayer().getWrongCount();
        }
    },
    SCORE("your score") {
        @Override
        public double read(GameContext context) {
            return context.getPlayer().getScore();
        }
    },
    OPPONENT_PIECES("opponent's pieces") {
        @Override
        public double read(GameContext context) {
            return context.getOpponent().getWrongCount();
        }
    },
    OPPONENT_SCORE("opponent's score") {
        @Override
        public double read(GameContext context) {
            return context.getOpponent().getScore();
        }
    },
    SECONDS("seconds taken to answer") {
        @Override
        public double read(GameContext context) {
            return context.getSeconds();
        }
    };

    private final String label;

    Fact(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public abstract double read(GameContext context);
}
