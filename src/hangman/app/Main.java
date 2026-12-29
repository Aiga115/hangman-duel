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
import hangman.player.ComputerPlayer;
import hangman.player.HumanPlayer;
import hangman.player.Player;
import hangman.rule.Rule;
import hangman.rule.RuleBook;
import hangman.rule.StarterRules;
import hangman.storage.QuestionLoader;
import hangman.storage.RuleLoader;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

/** Stage 6: files, profiles and a computer opponent, in the console. */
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
        ConsoleFiles files = new ConsoleFiles(input);
        GameMode mode = readMode(input);
        boolean solo = input.readNumber(
                "Opponent: 1 another person, 2 computer: ", 1, 2) == 2;
        Player first = readPlayer(input, 1, mode);
        Player second = solo ? readComputer(input, mode) : readPlayer(input, 2, mode);
        int count = input.readNumber("Questions for each player (1-5): ", 1, 5);
        RuleBook rules = readRules(input, files);

        List<Question> forSecond = prepare(input, files, first, second, count);
        List<Question> forFirst = solo
                ? computerQuestions(files, count)
                : prepare(input, files, second, first, count);
        if (forFirst.size() < count) {
            System.out.println("The computer needs packs/general.txt. "
                    + "Start the game from the project folder.");
            return;
        }

        Duel duel = new Duel(first, forFirst, second, forSecond, rules, mode, new Random());
        run(duel, input);
        printResult(first);
        printResult(second);
        saveStatistics(files, duel, solo ? List.of(first) : List.of(first, second));
    }

    private static ComputerPlayer readComputer(ConsoleInput input, GameMode mode) {
        int level = input.readNumber("Computer: 1 easy, 2 medium, 3 hard: ", 1, 3);
        double skill = switch (level) {
            case 1 -> 0.3;
            case 2 -> 0.6;
            default -> 0.85;
        };
        return new ComputerPlayer(mode.getMaxWrong(), skill, new Random());
    }

    /** Random questions from the pack that comes with the game. */
    private static List<Question> computerQuestions(ConsoleFiles files, int count) {
        List<Question> pack = new ArrayList<>(
                files.load(new QuestionLoader(), Path.of("packs", "general.txt")));
        Collections.shuffle(pack);
        return pack.subList(0, Math.min(count, pack.size()));
    }

    /** The author either types new questions or loads a saved pack. */
    private static List<Question> prepare(ConsoleInput input, ConsoleFiles files,
                                          Player author, Player guesser, int count) {
        System.out.println();
        System.out.println(author.getName() + " prepares questions for " + guesser.getName() + ".");
        QuestionLoader loader = new QuestionLoader();
        while (input.readNumber("Questions: 1 type new, 2 load a pack: ", 1, 2) == 2) {
            String name = files.askName("Pack name (Enter to cancel): ");
            if (name == null) {
                continue;
            }
            List<Question> pack = files.load(loader, packFile(name));
            if (pack.size() >= count) {
                return pack.subList(0, count);
            }
            System.out.println("That pack has " + pack.size() + " questions, you need " + count + ".");
        }

        List<Question> questions = writeFor(new ConsoleQuestionWriter(input), input,
                author, guesser, count);
        String name = files.askName("Save these as a pack? Name (Enter to skip): ");
        if (name != null) {
            files.save(loader, packFile(name), questions);
        }
        System.out.println("\n".repeat(50));     // scroll the answers out of sight
        return questions;
    }

    private static Path packFile(String name) {
        return Path.of("packs", name + ".txt");
    }

    private static void saveStatistics(ConsoleFiles files, Duel duel, List<Player> humans) {
        List<String> names = new ArrayList<>();
        List<Boolean> won = new ArrayList<>();
        List<Integer> scores = new ArrayList<>();
        for (Player player : humans) {
            names.add(player.getName());
            won.add(duel.getWinner().orElse(null) == player);
            scores.add(player.getScore());
        }
        System.out.println();
        files.updateProfiles(names, won, scores);
    }

    private static GameMode readMode(ConsoleInput input) {
        List<GameMode> modes = List.of(new ClassicMode(), new TimedMode(), new SurvivalMode());
        for (int i = 0; i < modes.size(); i++) {
            System.out.println((i + 1) + ") " + modes.get(i).getDescription());
        }
        return modes.get(input.readNumber("Game mode: ", 1, modes.size()) - 1);
    }

    private static RuleBook readRules(ConsoleInput input, ConsoleFiles files) {
        System.out.println();
        int start = input.readNumber(
                "Start with rules: 1 classic, 2 streak, 3 none, 4 saved: ", 1, 4);
        RuleBook book = switch (start) {
            case 1 -> StarterRules.classic();
            case 2 -> StarterRules.streak();
            default -> new RuleBook();
        };
        RuleLoader loader = new RuleLoader();
        if (start == 4) {
            String name = files.askName("Rules name: ");
            if (name != null) {
                files.load(loader, ruleFile(name)).forEach(book::add);
            }
        }

        ConsoleRuleBuilder builder = new ConsoleRuleBuilder(input);
        while (true) {
            System.out.println();
            for (Rule rule : book.getRules()) {
                System.out.println("- " + rule.describe());
            }
            if (input.readNumber("Make a new rule? 1 yes, 2 no: ", 1, 2) == 2) {
                String name = files.askName("Save these rules? Name (Enter to skip): ");
                if (name != null) {
                    files.save(loader, ruleFile(name), book.getRules());
                }
                return book;
            }
            try {
                book.add(builder.buildRule());
            } catch (InvalidRuleException e) {
                System.out.println(e.getMessage() + ". The rule was not added.");
            }
        }
    }

    private static Path ruleFile(String name) {
        return Path.of("data", "rules", name + ".txt");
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
        String lookAway = guesser instanceof ComputerPlayer ? "" : " (who should look away)";
        input.readLine(author.getName() + ", write questions for " + guesser.getName()
                + lookAway + ". Press Enter.");
        return writer.writeQuestions(count);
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
            if (player instanceof ComputerPlayer computer) {
                playComputerTurn(duel, computer, question);
                continue;
            }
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

    private static void playComputerTurn(Duel duel, ComputerPlayer computer, Question question) {
        String answer = computer.chooseAnswer(question);
        System.out.println("Computer answers: " + answer);
        try {
            System.out.println(duel.submit(answer) == AnswerResult.CORRECT ? "Correct!" : "Wrong!");
        } catch (InvalidInputException e) {
            throw new IllegalStateException("The computer gave an invalid answer", e);
        }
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
