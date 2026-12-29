package hangman.gui;

import hangman.model.WordQuestion;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

/** The blanks and a letter keyboard. */
public class WordAnswerPanel extends AnswerPanel {
    public WordAnswerPanel(WordQuestion question, Listener listener) {
        JLabel blanks = new JLabel(question.getMaskedAnswer(), SwingConstants.CENTER);
        blanks.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        add(blanks, BorderLayout.CENTER);

        JPanel keyboard = new JPanel(new GridLayout(3, 9, 3, 3));
        for (char c = 'a'; c <= 'z'; c++) {
            String letter = String.valueOf(c);
            JButton key = new JButton(letter);
            key.setEnabled(!question.getGuessedLetters().contains(c));
            key.addActionListener(e -> listener.answer(letter));
            keyboard.add(key);
        }
        add(keyboard, BorderLayout.SOUTH);
    }
}
