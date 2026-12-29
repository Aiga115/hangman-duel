package hangman.model;

import hangman.exceptions.InvalidInputException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** Several options labelled A, B, C...; a wrong option cannot be picked again. */
public class MultipleChoiceQuestion extends Question implements Hintable {
    private final List<String> options;
    private final int correctIndex;
    private final Set<Integer> wrongPicks = new LinkedHashSet<>();
    private boolean solved;

    public MultipleChoiceQuestion(String text, List<String> options, int correctIndex) {
        super(text, pickCorrect(options, correctIndex));
        this.options = List.copyOf(options);   // our own unchangeable copy
        this.correctIndex = correctIndex;
    }

    /** Static, because it must run before the object exists (inside super(...)). */
    private static String pickCorrect(List<String> options, int correctIndex) {
        if (options == null || options.size() < 2 || options.size() > 26) {
            throw new IllegalArgumentException("Give between 2 and 26 options");
        }
        for (String option : options) {
            if (option == null || option.isBlank() || option.contains("|")) {
                throw new IllegalArgumentException("Options must not be empty or contain |");
            }
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("No option at position " + correctIndex);
        }
        return options.get(correctIndex);
    }

    /** Only if at least three options are still open, so a real choice remains. */
    @Override
    public boolean canHint() {
        return !solved && options.size() - wrongPicks.size() > 2;
    }

    /** Crosses out the first wrong option that is still open. */
    @Override
    public void giveHint() {
        if (!canHint()) {
            return;
        }
        for (int i = 0; i < options.size(); i++) {
            if (i != correctIndex && !wrongPicks.contains(i)) {
                wrongPicks.add(i);
                return;
            }
        }
    }

    /** The list is unchangeable, so it is safe to hand out. */
    public List<String> getOptions() {
        return options;
    }

    public boolean isTried(int index) {
        return wrongPicks.contains(index);
    }

    @Override
    public QuestionType getType() {
        return QuestionType.MULTIPLE_CHOICE;
    }

    @Override
    public String guess(boolean knows, Random random) {
        int index = correctIndex;
        if (!knows) {
            List<Integer> open = new ArrayList<>();
            for (int i = 0; i < options.size(); i++) {
                if (!wrongPicks.contains(i)) {
                    open.add(i);
                }
            }
            index = open.get(random.nextInt(open.size()));
        }
        return String.valueOf((char) ('A' + index));
    }

    @Override
    public List<String> toFields() {
        List<String> fields = new ArrayList<>(
                List.of("CHOICE", getText(), String.valueOf(correctIndex)));
        fields.addAll(options);
        return fields;
    }

    @Override
    public String getDisplayText() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < options.size(); i++) {
            char label = (char) ('A' + i);     // 'A' + 1 is the number 66, cast back to 'B'
            sb.append(label).append(") ").append(options.get(i));
            if (wrongPicks.contains(i)) {
                sb.append("  (wrong)");
            }
            sb.append('\n');
        }
        return sb.toString().trim();
    }

    @Override
    public String getInputPrompt() {
        return "Choose a letter: ";
    }

    @Override
    public boolean isValidInput(String input) {
        if (input == null || input.trim().length() != 1) {
            return false;
        }
        int index = toIndex(input);
        return index >= 0 && index < options.size();
    }

    @Override
    public boolean check(String input) throws InvalidInputException {
        if (solved) {
            throw new InvalidInputException("This question is already solved.");
        }
        if (!isValidInput(input)) {
            char last = (char) ('A' + options.size() - 1);
            throw new InvalidInputException("Please enter a letter from A to " + last + ".");
        }
        int index = toIndex(input);
        if (wrongPicks.contains(index)) {
            throw new InvalidInputException("You already tried that option.");
        }
        if (index == correctIndex) {
            solved = true;
        } else {
            wrongPicks.add(index);
        }
        return solved;
    }

    /** "a" or "A" gives 0, "b" gives 1, and so on. */
    private int toIndex(String input) {
        return Character.toUpperCase(input.trim().charAt(0)) - 'A';
    }

    @Override
    public boolean isSolved() {
        return solved;
    }
}
