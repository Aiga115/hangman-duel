package hangman.gui;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/** Two buttons. */
public class TrueFalseAnswerPanel extends AnswerPanel {
    public TrueFalseAnswerPanel(Listener listener) {
        JPanel buttons = new JPanel();
        JButton yes = new JButton("True");
        yes.addActionListener(e -> listener.answer("t"));
        JButton no = new JButton("False");
        no.addActionListener(e -> listener.answer("f"));
        buttons.add(yes);
        buttons.add(no);
        add(buttons, BorderLayout.NORTH);
    }
}
