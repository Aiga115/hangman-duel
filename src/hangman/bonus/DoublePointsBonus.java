package hangman.bonus;

import hangman.model.Question;
import hangman.player.Player;

/** All points won for the next right answer count twice. */
public class DoublePointsBonus extends Bonus {
    public DoublePointsBonus() {
        super("Double points on your next right answer");
    }

    @Override
    public void apply(Player player, Question question) {
        player.doubleNextPoints();
    }
}
