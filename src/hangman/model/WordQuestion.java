package hangman.model;

import hangman.exceptions.InvalidInputException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class WordQuestion extends Question implements Hintable {
    private final Set<Character> guessed = new LinkedHashSet<>();

    public WordQuestion(String text, String answer) {
        super(text, answer);
        for (char c : getAnswer().toCharArray()) {
            if (!Character.isLetter(c) && c != ' ') {
                throw new IllegalArgumentException("Answer may contain only letters and spaces");
            }
        }
    }

    /** Only if at least two letters are hidden, so a hint never solves the word. */
    @Override
    public boolean canHint() {
        return hiddenLetters().size() > 1;
    }

    /** Reveals the first hidden letter. */
    @Override
    public void giveHint() {
        if (canHint()) {
            guessed.add(hiddenLetters().iterator().next());
        }
    }

    private Set<Character> hiddenLetters() {
        Set<Character> hidden = new LinkedHashSet<>();
        for (char c : getAnswer().toLowerCase().toCharArray()) {
            if (c != ' ' && !guessed.contains(c)) {
                hidden.add(c);
            }
        }
        return hidden;
    }

    @Override
    public QuestionType getType() {
        return QuestionType.WORD;
    }

    @Override
    public String guess(boolean knows, Random random) {
        List<Character> untried = new ArrayList<>();
        for (char c = 'a'; c <= 'z'; c++) {
            if (!guessed.contains(c)) {
                untried.add(c);
            }
        }
        if ((knows || untried.isEmpty()) && !hiddenLetters().isEmpty()) {
            return String.valueOf(hiddenLetters().iterator().next());
        }
        return String.valueOf(untried.get(random.nextInt(untried.size())));
    }

    @Override
    public List<String> toFields() {
        return List.of("WORD", getText(), getAnswer());
    }

    @Override
    public String getDisplayText() {
        return getMaskedAnswer();
    }

    @Override
    public String getInputPrompt() {
        return "Guess a letter: ";
    }

    @Override
    public boolean isValidInput(String input) {
        return input != null
                && input.trim().length() == 1
                && Character.isLetter(input.trim().charAt(0));
    }

    @Override
    public boolean check(String input) throws InvalidInputException {
        if (!isValidInput(input)) {
            throw new InvalidInputException("Please enter exactly one letter.");
        }
        char letter = Character.toLowerCase(input.trim().charAt(0));
        if (!guessed.add(letter)) {   // add() returns false if already present
            throw new InvalidInputException("You already guessed '" + letter + "'.");
        }
        return getAnswer().toLowerCase().indexOf(letter) >= 0;
    }

    public String getMaskedAnswer() {
        StringBuilder sb = new StringBuilder();
        for (char c : getAnswer().toLowerCase().toCharArray()) {
            if (c == ' ') {
                sb.append("  ");
            } else if (guessed.contains(c)) {
                sb.append(c).append(' ');
            } else {
                sb.append("_ ");
            }
        }
        return sb.toString().trim();
    }

    @Override
    public boolean isSolved() {
        for (char c : getAnswer().toLowerCase().toCharArray()) {
            if (c != ' ' && !guessed.contains(c)) {
                return false;
            }
        }
        return true;
    }

    public Set<Character> getGuessedLetters() {
        return Collections.unmodifiableSet(guessed);
    }
}
