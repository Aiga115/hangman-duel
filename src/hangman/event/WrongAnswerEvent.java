package hangman.event;

import hangman.rule.GameContext;
import hangman.rule.Trigger;

public class WrongAnswerEvent extends GameEvent {
    private final int pieces;

    public WrongAnswerEvent(GameContext context, int pieces) {
        super(context);
        this.pieces = pieces;
    }

    @Override
    public Trigger trigger() {
        return Trigger.WRONG_ANSWER;
    }

    @Override
    public void apply(EventEngine engine) {
        getContext().getPlayer().recordWrong(pieces);
    }
}
