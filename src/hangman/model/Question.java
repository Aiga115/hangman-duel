package hangman.model;

import hangman.exceptions.InvalidInputException;

import java.util.List;
import java.util.Random;

/**
 * Common ancestor of every question type. It stores what all questions share
 * (text and answer) and forces each subclass to define its own validation
 * and checking rules.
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
        if (text.contains("|") || answer.contains("|")) {
            throw new IllegalArgumentException("The character | is not allowed");
        }
        this.text = text.trim();
        this.answer = answer.trim();
    }

    public String getText() {
        return text;
    }

    /** Visible only to subclasses: the player must never read the answer directly. */
    protected String getAnswer() {
        return answer;
    }

    public abstract QuestionType getType();

    /**
     * An input a computer player would give. If it knows the answer it gives a
     * right one, otherwise a random one. The answer itself is never handed out.
     */
    public abstract String guess(boolean knows, Random random);

    /** The parts of this question, in the order they are saved in a pack. */
    public abstract List<String> toFields();

    /** What the player sees under the question text. */
    public abstract String getDisplayText();

    /** What to ask the player to type. */
    public abstract String getInputPrompt();

    /** Is this input acceptable for this kind of question? */
    public abstract boolean isValidInput(String input);

    /** Is the input correct? Throws if the input is not acceptable. */
    public abstract boolean check(String input) throws InvalidInputException;

    /** Has the player fully answered the question? */
    public abstract boolean isSolved();

    /** Can the player still answer? By default a question stays open until solved. */
    public boolean isFinished() {
        return isSolved();
    }

    /** Hangman pieces added by one wrong answer. A subclass may override it. */
    public int getWrongPenalty() {
        return 1;
    }
}
