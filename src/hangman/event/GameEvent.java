package hangman.event;

import hangman.rule.GameContext;
import hangman.rule.Trigger;

/** Something that happened in the duel and waits in the queue. */
public abstract class GameEvent {
    private final GameContext context;

    protected GameEvent(GameContext context) {
        this.context = context;
    }

    public GameContext getContext() {
        return context;
    }

    /** Which rules should be checked after this event. */
    public abstract Trigger trigger();

    /** What the game itself does, before the players' rules. */
    public abstract void apply(EventEngine engine);
}
