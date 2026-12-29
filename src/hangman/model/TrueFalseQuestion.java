package hangman.model;

import hangman.exceptions.InvalidInputException;

/** One attempt only, so a wrong answer costs two pieces. */
public class TrueFalseQuestion extends Question {
    private final boolean correct;
    private boolean answered;
    private boolean solved;

    public TrueFalseQuestion(String text, boolean correct) {
        super(text, String.valueOf(correct));
        this.correct = correct;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.TRUE_FALSE;
    }

    @Override
    public String getDisplayText() {
        return "True or false?";
    }

    @Override
    public String getInputPrompt() {
        return "Type t or f: ";
    }

    @Override
    public boolean isValidInput(String input) {
        if (input == null) {
            return false;
        }
        String value = input.trim().toLowerCase();
        return value.equals("t") || value.equals("f")
                || value.equals("true") || value.equals("false");
    }

    @Override
    public boolean check(String input) throws InvalidInputException {
        if (answered) {
            throw new InvalidInputException("This question was already answered.");
        }
        if (!isValidInput(input)) {
            throw new InvalidInputException("Please type t (true) or f (false).");
        }
        boolean guess = input.trim().toLowerCase().startsWith("t");
        answered = true;
        solved = (guess == correct);
        return solved;
    }

    @Override
    public boolean isSolved() {
        return solved;
    }

    @Override
    public boolean isFinished() {
        return answered;
    }

    @Override
    public int getWrongPenalty() {
        return 2;
    }
}
