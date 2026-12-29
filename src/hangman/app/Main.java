package hangman.app;

import hangman.exceptions.InvalidInputException;
import hangman.model.HangmanState;
import hangman.model.WordQuestion;

import java.util.Scanner;

/** one player, one word question, console only*/
public class Main {
    public static void main(String[] args) {
        WordQuestion question = new WordQuestion("Which language is this project written in?", "java");
        HangmanState state = new HangmanState();

        try (Scanner in = new Scanner(System.in)) {
            System.out.println("Question: " + question.getText());

            while (!question.isSolved() && !state.isDefeated()) {
                System.out.println();
                System.out.println(question.getMaskedAnswer());
                System.out.println("Wrong guesses: " + state.getWrongCount() + "/" + state.getMaxWrong());
                System.out.print("Guess a letter: ");

                if (!in.hasNextLine()) {
                    break;
                }
                String input = in.nextLine();

                try {
                    if (question.check(input)) {
                        System.out.println("Correct!");
                    } else {
                        state.addWrong();
                        System.out.println("Wrong!");
                    }
                } catch (InvalidInputException e) {
                    System.out.println(e.getMessage());   // does not cost a wrong guess
                }
            }
        }

        System.out.println();
        if (question.isSolved()) {
            System.out.println("You won! The answer is: " + question.getMaskedAnswer());
        } else if (state.isDefeated()) {
            System.out.println("You lost.");
        }
    }
}
