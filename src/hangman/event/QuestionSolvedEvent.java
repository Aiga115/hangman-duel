package hangman.event;

import hangman.mode.GameMode;
import hangman.rule.GameContext;
import hangman.rule.Trigger;

public class QuestionSolvedEvent extends GameEvent {
    private final GameMode mode;

    public QuestionSolvedEvent(GameContext context, GameMode mode) {
        super(context);
        this.mode = mode;
    }

    @Override
    public Trigger trigger() {
        return Trigger.QUESTION_SOLVED;
    }

    @Override
    public void apply(EventEngine engine) {
        mode.onQuestionSolved(getContext().getPlayer());
    }
}
