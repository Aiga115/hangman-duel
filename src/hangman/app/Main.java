package hangman.app;

import hangman.exceptions.InvalidInputException;
import hangman.game.Duel;
import hangman.model.Question;
import hangman.player.HumanPlayer;
import hangman.player.Player;
import hangman.scoring.ClassicScoring;
import hangman.scoring.ScoringRule;
import hangman.scoring.StreakScoring;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/** Stage 3: two-player duel in the console. */
public class Main {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            play(new ConsoleInput(scanner));
        } catch (NoSuchElementException e) {
            System.out.println();
            System.out.println("Game closed.");
        }
    }

    private static void play(ConsoleInput input) {
        Player first = readPlayer(input, 1);
        Player second = readPlayer(input, 2);
        int count = input.readNumber("Questions for each player (1-5): ", 1, 5);
        ScoringRule scoring = input.readNumber("Scoring: 1 classic, 2 streak: ", 1, 2) == 1
                ? new ClassicScoring()
                : new StreakScoring();

        ConsoleQuestionWriter writer = new ConsoleQuestionWriter(input);
        List<Question> forSecond = writeFor(writer, input, first, second, count);
        List<Question> forFirst = writeFor(writer, input, second, first, count);

        run(new Duel(first, forFirst, second, forSecond, scoring), input);
        printResult(first);
        printResult(second);
    }

    private static Player readPlayer(ConsoleInput input, int number) {
        while (true) {
            try {
                return new HumanPlayer(input.readLine("Name of player " + number + ": "));
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private static List<Question> writeFor(ConsoleQuestionWriter writer, ConsoleInput input,
                                           Player author, Player guesser, int count) {
        System.out.println();
        input.readLine(author.getName() + ", write questions for " + guesser.getName()
                + " (who should look away). Press Enter.");
        List<Question> questions = writer.writeQuestions(count);
        System.out.println("\n".repeat(50));     // scroll the answers out of sight
        return questions;
    }

    private static void run(Duel duel, ConsoleInput input) {
        Question shown = null;
        while (!duel.isOver()) {
            Player player = duel.getCurrentPlayer();
            Question question = duel.getCurrentQuestion();
            if (question != shown) {             // a new question starts
                System.out.println();
                System.out.println("--- " + player.getName() + "'s turn ---");
                System.out.println("Question: " + question.getText());
                shown = question;
            }
            System.out.println();
            System.out.println(question.getDisplayText());
            System.out.println("Pieces: " + player.getWrongCount() + "/" + player.getMaxWrong()
                    + "   Score: " + player.getScore());
            try {
                boolean correct = duel.submit(input.readLine(question.getInputPrompt()));
                System.out.println(correct ? "Correct!" : "Wrong!");
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        }

        System.out.println();
        System.out.println(duel.getWinner()
                .map(winner -> winner.getName() + " wins!")
                .orElse("It is a draw."));
    }

    private static void printResult(Player player) {
        System.out.println(player.getName() + ": " + player.getWrongCount() + " pieces, "
                + player.getScore() + " points");
    }
}
