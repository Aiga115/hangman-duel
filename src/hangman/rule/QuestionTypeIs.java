package hangman.rule;

import hangman.model.QuestionType;

/** True for one kind of question. */
public class QuestionTypeIs implements Condition {
    private final QuestionType type;

    public QuestionTypeIs(QuestionType type) {
        this.type = type;
    }

    @Override
    public boolean test(GameContext context) {
        return context.getQuestion().getType() == type;
    }

    @Override
    public String describe() {
        return "question is " + type.name().toLowerCase().replace('_', ' ');
    }

    @Override
    public String toCode() {
        return "TYPE " + type.name();
    }
}
