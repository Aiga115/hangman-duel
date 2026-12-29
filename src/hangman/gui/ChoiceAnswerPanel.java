package hangman.gui;

import hangman.model.MultipleChoiceQuestion;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/** One button for each option; wrong ones are switched off. */
public class ChoiceAnswerPanel extends AnswerPanel {
    public ChoiceAnswerPanel(MultipleChoiceQuestion question, Listener listener) {
        JPanel buttons = new JPanel(new GridLayout(0, 1, 5, 5));
        for (int i = 0; i < question.getOptions().size(); i++) {
            String label = String.valueOf((char) ('A' + i));
            JButton button = new JButton(label + ") " + question.getOptions().get(i));
            button.setEnabled(!question.isTried(i));
            button.addActionListener(e -> listener.answer(label));
            buttons.add(button);
        }
        add(buttons, BorderLayout.NORTH);
    }
}
