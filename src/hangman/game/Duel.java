package hangman.game;

import hangman.exceptions.InvalidInputException;
import hangman.model.Question;
import hangman.player.Player;
import hangman.scoring.ScoringRule;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Optional;
import java.util.Queue;

/**
 * The rules of a two-player duel. It never reads or prints anything, so the
 * console now and the Swing window later can both drive it.
 */
public class Duel {
    private final Player first;
    private final Player second;
    private final Queue<Question> firstQueue;    // questions the first player must answer
    private final Queue<Question> secondQueue;
    private final ScoringRule scoring;
    private boolean firstTurn = true;

    public Duel(Player first, List<Question> forFirst,
                Player second, List<Question> forSecond, ScoringRule scoring) {
        if (forFirst.isEmpty() || forFirst.size() != forSecond.size()) {
            throw new IllegalArgumentException("Both players need the same number of questions");
        }
        this.first = first;
        this.second = second;
        this.firstQueue = new ArrayDeque<>(forFirst);
        this.secondQueue = new ArrayDeque<>(forSecond);
        this.scoring = scoring;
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

    /**
     * The current player answers the current question. The turn passes only
     * when that question is finished. Bad input throws and changes nothing.
     */
    public boolean submit(String input) throws InvalidInputException {
        requireRunning();
        Player player = getCurrentPlayer();
        Question question = currentQueue().peek();
        boolean correct = question.check(input);

        if (correct) {
            player.recordCorrect();
        } else {
            player.recordWrong(question.getWrongPenalty());
        }
        player.addPoints(scoring.pointsFor(correct, player.getStreak()));

        if (question.isFinished()) {
            currentQueue().remove();
            firstTurn = !firstTurn;
        }
        return correct;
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

    private Queue<Question> currentQueue() {
        return firstTurn ? firstQueue : secondQueue;
    }

    private void requireRunning() {
        if (isOver()) {
            throw new IllegalStateException("The duel is already over");
        }
    }
}
