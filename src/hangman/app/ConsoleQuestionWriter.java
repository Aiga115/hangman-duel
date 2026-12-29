package hangman.app;

import hangman.model.MultipleChoiceQuestion;
import hangman.model.Question;
import hangman.model.TrueFalseQuestion;
import hangman.model.WordQuestion;

import java.util.ArrayList;
import java.util.List;

/** Lets a player type new questions for the opponent. */
public class ConsoleQuestionWriter {
    private final ConsoleInput input;

    public ConsoleQuestionWriter(ConsoleInput input) {
        this.input = input;
    }

    public List<Question> writeQuestions(int count) {
        List<Question> questions = new ArrayList<>();
        while (questions.size() < count) {
            System.out.println();
            System.out.println("Question " + (questions.size() + 1) + " of " + count);
            try {
                questions.add(writeOne());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + ". Try again.");
            }
        }
        return questions;
    }

    private Question writeOne() {
        int type = input.readNumber("Type: 1 word, 2 multiple choice, 3 true/false: ", 1, 3);
        String text = input.readLine("Question text: ");

        if (type == 1) {
            return new WordQuestion(text, input.readLine("Answer (letters and spaces): "));
        }
        if (type == 2) {
            int size = input.readNumber("How many options (2-6): ", 2, 6);
            List<String> options = new ArrayList<>();
            for (int i = 1; i <= size; i++) {
                options.add(input.readLine("Option " + i + ": "));
            }
            int correct = input.readNumber("Number of the correct option: ", 1, size);
            return new MultipleChoiceQuestion(text, options, correct - 1);
        }
        int answer = input.readNumber("Correct answer: 1 true, 2 false: ", 1, 2);
        return new TrueFalseQuestion(text, answer == 1);
    }
}
