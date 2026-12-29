package hangman.model;

import hangman.exceptions.InvalidInputException;

/**
    Common ancestor of every question type. It stores what all questions share
    and forces each subclass to define its own validation
    and checking rules.
*/

public abstract class Question {
    private final String text;
    private final String answer;

    protected Question(String text, String answer) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Question text must not be empty");
        }
        if (answer == null || answer.isBlank()) {
            throw new IllegalArgumentException("Answer must not be empty");
        }
        this.text = text.trim();
        this.answer = answer.trim();
    }
    public String getText() {
        return text;
    }
    protected String getAnswer() {
        return answer;
    }

    public abstract boolean isValidInput(String input);
    public abstract boolean check(String input) throws InvalidInputException;
    public abstract boolean isSolved();
}
