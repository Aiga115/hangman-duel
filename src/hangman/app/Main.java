package hangman.app;

import hangman.exceptions.InvalidInputException;
import hangman.model.HangmanState;
import hangman.model.MultipleChoiceQuestion;
import hangman.model.Question;
import hangman.model.TrueFalseQuestion;
import hangman.model.WordQuestion;

import java.util.List;
import java.util.Scanner;

/** Stage 2: one player, three question types, console only. */
public class Main {
    public static void main(String[] args) {
        List<Question> questions = List.of(
                new WordQuestion("Which language is this project written in?", "java"),
                new MultipleChoiceQuestion("Which keyword makes a class inherit from another?",
                        List.of("implements", "extends", "imports", "inherits"), 1),
                new TrueFalseQuestion("An abstract class can be created with new.", false));
        HangmanState state = new HangmanState();   // one drawing for all questions

        try (Scanner in = new Scanner(System.in)) {
            for (Question question : questions) {
                if (state.isDefeated() || !play(question, state, in)) {
                    break;
                }
            }
        }

        System.out.println();
        if (state.isDefeated()) {
            System.out.println("You lost.");
        } else if (questions.stream().allMatch(Question::isFinished)) {
            System.out.println("You survived with " + state.getWrongCount() + "/"
                    + state.getMaxWrong() + " pieces.");
        }
    }

    /** Plays one question of any type. Returns false if the input was closed. */
    private static boolean play(Question question, HangmanState state, Scanner in) {
        System.out.println();
        System.out.println("Question: " + question.getText());

        while (!question.isFinished() && !state.isDefeated()) {
            System.out.println();
            System.out.println(question.getDisplayText());
            System.out.println("Wrong guesses: " + state.getWrongCount() + "/" + state.getMaxWrong());
            System.out.print(question.getInputPrompt());

            if (!in.hasNextLine()) {
                return false;
            }

            try {
                if (question.check(in.nextLine())) {
                    System.out.println("Correct!");
                } else {
                    state.addWrong(question.getWrongPenalty());
                    System.out.println("Wrong!");
                }
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());   // does not cost a wrong guess
            }
        }
        return true;
    }
}
