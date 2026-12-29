package hangman.event;

import hangman.rule.GameContext;
import hangman.rule.Trigger;

import java.util.Random;

/** A turn begins. Sometimes chance adds a random event (Monte Carlo). */
public class TurnStartEvent extends GameEvent {
    private static final double RANDOM_EVENT_CHANCE = 0.2;

    private final Random random;

    public TurnStartEvent(GameContext context, Random random) {
        super(context);
        this.random = random;
    }

    @Override
    public Trigger trigger() {
        return Trigger.TURN_START;
    }

    @Override
    public void apply(EventEngine engine) {
        if (random.nextDouble() < RANDOM_EVENT_CHANCE) {
            engine.post(random.nextBoolean()
                    ? new LuckyBonusEvent(getContext(), random)
                    : new TrapEvent(getContext()));
        }
    }
}
