package hangman.rule;

/** The moment a rule is checked: the WHEN part. */
public enum Trigger {
    CORRECT_ANSWER("an answer is right"),
    WRONG_ANSWER("an answer is wrong or too late"),
    QUESTION_SOLVED("a question is solved"),
    TURN_START("a turn starts"),
    RANDOM_EVENT("a random event happens");

    private final String label;

    Trigger(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
