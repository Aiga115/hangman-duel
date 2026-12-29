package hangman.event;

import hangman.bonus.Bonus;
import hangman.bonus.DoublePointsBonus;
import hangman.bonus.HintBonus;
import hangman.rule.GameContext;
import hangman.rule.Trigger;

import java.util.Random;

/** A random gift: one more bonus. */
public class LuckyBonusEvent extends GameEvent {
    private final Random random;

    public LuckyBonusEvent(GameContext context, Random random) {
        super(context);
        this.random = random;
    }

    @Override
    public Trigger trigger() {
        return Trigger.RANDOM_EVENT;
    }

    @Override
    public void apply(EventEngine engine) {
        Bonus bonus = random.nextBoolean() ? new HintBonus() : new DoublePointsBonus();
        getContext().getPlayer().addBonus(bonus);
        engine.addMessage("Lucky! " + getContext().getPlayer().getName()
                + " found a bonus: " + bonus.getName());
    }
}
