package hangman.app;

import hangman.exceptions.InvalidInputException;
import hangman.bonus.Bonus;
import hangman.exceptions.InvalidRuleException;
import hangman.game.AnswerResult;
import hangman.game.Duel;
import hangman.mode.ClassicMode;
import hangman.mode.GameMode;
import hangman.mode.SurvivalMode;
import hangman.mode.TimedMode;
import hangman.model.Question;
import hangman.player.HumanPlayer;
import hangman.player.Player;
import hangman.rule.Rule;
import hangman.rule.RuleBook;
import hangman.rule.StarterRules;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

/** Stage 5: two-player duel with player-made rules, in the console. */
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
        GameMode mode = readMode(input);
        Player first = readPlayer(input, 1, mode);
        Player second = readPlayer(input, 2, mode);
        int count = input.readNumber("Questions for each player (1-5): ", 1, 5);
        RuleBook rules = readRules(input);

        ConsoleQuestionWriter writer = new ConsoleQuestionWriter(input);
        List<Question> forSecond = writeFor(writer, input, first, second, count);
        List<Question> forFirst = writeFor(writer, input, second, first, count);

        run(new Duel(first, forFirst, second, forSecond, rules, mode, new Random()), input);
        printResult(first);
        printResult(second);
    }

    private static GameMode readMode(ConsoleInput input) {
        List<GameMode> modes = List.of(new ClassicMode(), new TimedMode(), new SurvivalMode());
        for (int i = 0; i < modes.size(); i++) {
            System.out.println((i + 1) + ") " + modes.get(i).getDescription());
        }
        return modes.get(input.readNumber("Game mode: ", 1, modes.size()) - 1);
    }

    private static RuleBook readRules(ConsoleInput input) {
        System.out.println();
        int start = input.readNumber(
                "Start with rules: 1 classic, 2 streak, 3 none: ", 1, 3);
        RuleBook book = switch (start) {
            case 1 -> StarterRules.classic();
            case 2 -> StarterRules.streak();
            default -> new RuleBook();
        };

        ConsoleRuleBuilder builder = new ConsoleRuleBuilder(input);
        while (true) {
            System.out.println();
            for (Rule rule : book.getRules()) {
                System.out.println("- " + rule.describe());
            }
            if (input.readNumber("Make a new rule? 1 yes, 2 no: ", 1, 2) == 2) {
                return book;
            }
            try {
                book.add(builder.buildRule());
            } catch (InvalidRuleException e) {
                System.out.println(e.getMessage() + ". The rule was not added.");
            }
        }
    }

    private static Player readPlayer(ConsoleInput input, int number, GameMode mode) {
        while (true) {
            try {
                return new HumanPlayer(input.readLine("Name of player " + number + ": "),
                        mode.getMaxWrong());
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
            duel.takeMessages().forEach(System.out::println);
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
            if (!player.getBonuses().isEmpty()) {
                System.out.println("Type ! to use a bonus.");
            }
            try {
                long start = System.nanoTime();
                String answer = input.readLine(question.getInputPrompt());
                double seconds = (System.nanoTime() - start) / 1e9;

                if (answer.equals("!")) {
                    chooseBonus(duel, player, input);
                    continue;
                }
                AnswerResult result = duel.submit(answer, seconds);
                System.out.println(switch (result) {
                    case CORRECT -> "Correct!";
                    case WRONG -> "Wrong!";
                    case TOO_LATE -> "Too slow! One piece added.";
                });
            } catch (InvalidInputException e) {
                System.out.println(e.getMessage());
            }
        }

        duel.takeMessages().forEach(System.out::println);
        System.out.println();
        System.out.println(duel.getWinner()
                .map(winner -> winner.getName() + " wins!")
                .orElse("It is a draw."));
    }

    private static void chooseBonus(Duel duel, Player player, ConsoleInput input) {
        List<Bonus> bonuses = player.getBonuses();
        if (bonuses.isEmpty()) {
            System.out.println("You have no bonuses left.");
            return;
        }
        for (int i = 0; i < bonuses.size(); i++) {
            System.out.println((i + 1) + ") " + bonuses.get(i).getName());
        }
        int choice = input.readNumber("Bonus number (0 to cancel): ", 0, bonuses.size());
        if (choice > 0 && !duel.useBonus(choice - 1)) {
            System.out.println("That bonus cannot be used on this question.");
        }
    }

    private static void printResult(Player player) {
        System.out.println(player.getName() + ": " + player.getWrongCount() + " pieces, "
                + player.getScore() + " points");
    }
}
