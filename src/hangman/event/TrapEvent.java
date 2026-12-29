package hangman.event;

import hangman.rule.GameContext;
import hangman.rule.Trigger;

/** A random obstacle: the player loses points. */
public class TrapEvent extends GameEvent {
    private static final int LOSS = 5;

    public TrapEvent(GameContext context) {
        super(context);
    }

    @Override
    public Trigger trigger() {
        return Trigger.RANDOM_EVENT;
    }

    @Override
    public void apply(EventEngine engine) {
        getContext().getPlayer().addPoints(-LOSS);
        engine.addMessage("A trap! " + getContext().getPlayer().getName()
                + " loses up to " + LOSS + " points.");
    }
}
