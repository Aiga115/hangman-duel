package hangman.player;

import hangman.bonus.Bonus;
import hangman.bonus.DoublePointsBonus;
import hangman.bonus.HintBonus;
import hangman.model.HangmanState;
import hangman.model.Question;

import java.util.ArrayList;
import java.util.List;

/** A person playing: a name, a score, a streak and an own hangman drawing. */
public class HumanPlayer implements Player {
    private final String name;
    private final HangmanState hangman;
    private final List<Bonus> bonuses = new ArrayList<>(
            List.of(new HintBonus(), new DoublePointsBonus()));
    private int score;
    private int streak;
    private boolean doubleNext;

    public HumanPlayer(String name) {
        this(name, HangmanState.DEFAULT_MAX_WRONG);
    }

    public HumanPlayer(String name, int maxWrong) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be empty");
        }
        this.name = name.trim();
        this.hangman = new HangmanState(maxWrong);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getScore() {
        return score;
    }

    @Override
    public int getStreak() {
        return streak;
    }

    @Override
    public int getWrongCount() {
        return hangman.getWrongCount();
    }

    @Override
    public int getMaxWrong() {
        return hangman.getMaxWrong();
    }

    @Override
    public boolean isDefeated() {
        return hangman.isDefeated();
    }

    @Override
    public void recordCorrect() {
        streak++;
    }

    @Override
    public void recordWrong(int pieces) {
        hangman.addWrong(pieces);
        streak = 0;
    }

    @Override
    public void addPoints(int points) {
        int change = points;
        if (doubleNext && points > 0) {
            change = points * 2;
        }
        score = Math.max(0, score + change);
    }

    @Override
    public void heal(int pieces) {
        hangman.removeWrong(pieces);
    }

    @Override
    public void doubleNextPoints() {
        doubleNext = true;
    }

    @Override
    public void endDoublePoints() {
        doubleNext = false;
    }

    @Override
    public void addBonus(Bonus bonus) {
        bonuses.add(bonus);
    }

    @Override
    public List<Bonus> getBonuses() {
        return List.copyOf(bonuses);
    }

    @Override
    public boolean useBonus(int index, Question question) {
        Bonus bonus = bonuses.get(index);
        if (!bonus.canUse(question)) {
            return false;
        }
        bonus.apply(this, question);
        bonuses.remove(index);
        return true;
    }
}
