package hangman.gui;

import hangman.model.MultipleChoiceQuestion;
import hangman.model.Question;
import hangman.model.WordQuestion;

import javax.swing.JPanel;
import java.awt.BorderLayout;

/**
 * The buttons for answering one question. Each question type has a subclass.
 * A button sends the same text a player would type in the console.
 */
public abstract class AnswerPanel extends JPanel {
    public interface Listener {
        void answer(String input);
    }

    protected AnswerPanel() {
        super(new BorderLayout(5, 10));
    }

    /** Chooses the panel that fits the question. */
    public static AnswerPanel forQuestion(Question question, Listener listener) {
        return switch (question.getType()) {
            case WORD -> new WordAnswerPanel((WordQuestion) question, listener);
            case MULTIPLE_CHOICE ->
                    new ChoiceAnswerPanel((MultipleChoiceQuestion) question, listener);
            case TRUE_FALSE -> new TrueFalseAnswerPanel(listener);
        };
    }
}
