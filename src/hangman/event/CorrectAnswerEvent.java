package hangman.event;

import hangman.rule.GameContext;
import hangman.rule.Trigger;

public class CorrectAnswerEvent extends GameEvent {
    public CorrectAnswerEvent(GameContext context) {
        super(context);
    }

    @Override
    public Trigger trigger() {
        return Trigger.CORRECT_ANSWER;
    }

    @Override
    public void apply(EventEngine engine) {
        getContext().getPlayer().recordCorrect();
    }
}
