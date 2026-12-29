package hangman.game;

import hangman.event.CorrectAnswerEvent;
import hangman.event.EventEngine;
import hangman.event.QuestionSolvedEvent;
import hangman.event.TurnStartEvent;
import hangman.event.WrongAnswerEvent;
import hangman.exceptions.InvalidInputException;
import hangman.mode.ClassicMode;
import hangman.mode.GameMode;
import hangman.model.Question;
import hangman.player.Player;
import hangman.rule.GameContext;
import hangman.rule.RuleBook;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.Random;

/**
 * The rules of a two-player duel. It never reads or prints anything, so the
 * console now and the Swing window later can both drive it.
 */
public class Duel {
    private final Player first;
    private final Player second;
    private final Queue<Question> firstQueue;    // questions the first player must answer
    private final Queue<Question> secondQueue;
    private final EventEngine engine;
    private final GameMode mode;
    private final Random random;
    private boolean firstTurn = true;

    /** A classic-mode duel with real chance. */
    public Duel(Player first, List<Question> forFirst,
                Player second, List<Question> forSecond, RuleBook rules) {
        this(first, forFirst, second, forSecond, rules, new ClassicMode(), new Random());
    }

    public Duel(Player first, List<Question> forFirst,
                Player second, List<Question> forSecond, RuleBook rules,
                GameMode mode, Random random) {
        if (forFirst.isEmpty() || forFirst.size() != forSecond.size()) {
            throw new IllegalArgumentException("Both players need the same number of questions");
        }
        this.first = first;
        this.second = second;
        this.firstQueue = new ArrayDeque<>(forFirst);
        this.secondQueue = new ArrayDeque<>(forSecond);
        this.engine = new EventEngine(rules);
        this.mode = mode;
        this.random = random;
        startTurn();
    }

    public Player getCurrentPlayer() {
        return firstTurn ? first : second;
    }

    public Question getCurrentQuestion() {
        requireRunning();
        return currentQueue().peek();
    }

    public boolean isOver() {
        return first.isDefeated() || second.isDefeated()
                || (firstQueue.isEmpty() && secondQueue.isEmpty());
    }

    /** An answer given at once (no time measured). */
    public AnswerResult submit(String input) throws InvalidInputException {
        return submit(input, 0);
    }

    /**
     * The current player answers the current question. The answer becomes an
     * event, and the engine applies it and then the rules. Bad input throws and
     * changes nothing. A too slow answer is not even looked at.
     */
    public AnswerResult submit(String input, double seconds) throws InvalidInputException {
        requireRunning();
        Player player = getCurrentPlayer();
        Question question = currentQueue().peek();
        GameContext context = context(seconds);
        AnswerResult result;

        if (mode.isTooLate(seconds)) {
            result = AnswerResult.TOO_LATE;
            engine.post(new WrongAnswerEvent(context, 1));
        } else if (question.check(input)) {
            result = AnswerResult.CORRECT;
            engine.post(new CorrectAnswerEvent(context));
        } else {
            result = AnswerResult.WRONG;
            engine.post(new WrongAnswerEvent(context, question.getWrongPenalty()));
        }
        if (question.isSolved()) {
            engine.post(new QuestionSolvedEvent(context, mode));
        }
        engine.run();

        if (result == AnswerResult.CORRECT) {
            player.endDoublePoints();
        }
        if (question.isFinished()) {
            currentQueue().remove();
            firstTurn = !firstTurn;
            if (!isOver()) {
                startTurn();
            }
        }
        return result;
    }

    /** What happened since the last call: rules that fired and random events. */
    public List<String> takeMessages() {
        return engine.takeLog();
    }

    /** The current player uses a bonus on the current question. */
    public boolean useBonus(int index) {
        requireRunning();
        return getCurrentPlayer().useBonus(index, currentQueue().peek());
    }

    /**
     * The winner has fewer hangman pieces; if equal, the higher score.
     * An empty result means a draw.
     */
    public Optional<Player> getWinner() {
        if (!isOver()) {
            throw new IllegalStateException("The duel is not over yet");
        }
        if (first.getWrongCount() != second.getWrongCount()) {
            return Optional.of(first.getWrongCount() < second.getWrongCount() ? first : second);
        }
        if (first.getScore() != second.getScore()) {
            return Optional.of(first.getScore() > second.getScore() ? first : second);
        }
        return Optional.empty();
    }

    private void startTurn() {
        engine.post(new TurnStartEvent(context(0), random));
        engine.run();
    }

    private GameContext context(double seconds) {
        Player opponent = firstTurn ? second : first;
        return new GameContext(getCurrentPlayer(), opponent, currentQueue().peek(), seconds);
    }

    private Queue<Question> currentQueue() {
        return firstTurn ? firstQueue : secondQueue;
    }

    private void requireRunning() {
        if (isOver()) {
            throw new IllegalStateException("The duel is already over");
        }
    }
}
