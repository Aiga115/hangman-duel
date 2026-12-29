package hangman.gui;

import hangman.exceptions.CorruptedFileException;
import hangman.model.MultipleChoiceQuestion;
import hangman.model.Question;
import hangman.model.QuestionType;
import hangman.model.TrueFalseQuestion;
import hangman.model.WordQuestion;
import hangman.player.Player;
import hangman.storage.GameFiles;
import hangman.storage.QuestionLoader;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** One player writes (or loads) the questions for the other. */
public class QuestionEditorPanel extends JPanel {
    public interface Listener {
        void done(List<Question> questions);
    }

    private static final int OPTION_FIELDS = 4;

    private final int needed;
    private final Listener listener;
    private final List<Question> questions = new ArrayList<>();
    private final JLabel progress = new JLabel();
    private final LabeledCombo<QuestionType> type = new LabeledCombo<>(QuestionType.values(),
            t -> t.name().toLowerCase().replace('_', ' '));
    private final JTextField text = new JTextField();
    private final JTextField wordAnswer = new JTextField();
    private final JTextField[] options = new JTextField[OPTION_FIELDS];
    private final JRadioButton[] correct = new JRadioButton[OPTION_FIELDS];
    private final JRadioButton isTrue = new JRadioButton("True", true);
    private final JRadioButton isFalse = new JRadioButton("False");

    public QuestionEditorPanel(Player author, Player guesser, int needed, Listener listener) {
        super(new BorderLayout(10, 10));
        this.needed = needed;
        this.listener = listener;
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new GridLayout(0, 1, 5, 5));
        top.add(new JLabel(author.getName() + " writes questions for " + guesser.getName()));
        top.add(progress);
        top.add(type);
        top.add(new JLabel("Question text"));
        top.add(text);
        add(top, BorderLayout.NORTH);

        // one "card" of fields for each question type; only one is visible
        CardLayout cards = new CardLayout();
        JPanel fields = new JPanel(cards);
        fields.add(wordCard(), QuestionType.WORD.name());
        fields.add(choiceCard(), QuestionType.MULTIPLE_CHOICE.name());
        fields.add(trueFalseCard(), QuestionType.TRUE_FALSE.name());
        type.addActionListener(e -> cards.show(fields, type.getChoice().name()));
        add(fields, BorderLayout.CENTER);

        JButton addButton = new JButton("Add question");
        addButton.addActionListener(e -> addQuestion());
        JButton loadButton = new JButton("Load a pack...");
        loadButton.addActionListener(e -> loadPack());
        JPanel buttons = new JPanel();
        buttons.add(addButton);
        buttons.add(loadButton);
        add(buttons, BorderLayout.SOUTH);
        showProgress();
    }

    private JPanel wordCard() {
        JPanel card = new JPanel(new GridLayout(6, 1, 5, 5));
        card.add(new JLabel("Answer (letters and spaces)"));
        card.add(wordAnswer);
        return card;
    }

    private JPanel choiceCard() {
        JPanel card = new JPanel(new GridLayout(6, 1, 5, 5));
        card.add(new JLabel("Options (leave unused ones empty) and mark the correct one"));
        ButtonGroup group = new ButtonGroup();
        for (int i = 0; i < OPTION_FIELDS; i++) {
            options[i] = new JTextField();
            correct[i] = new JRadioButton("correct", i == 0);
            group.add(correct[i]);
            JPanel row = new JPanel(new BorderLayout(5, 0));
            row.add(options[i], BorderLayout.CENTER);
            row.add(correct[i], BorderLayout.EAST);
            card.add(row);
        }
        return card;
    }

    private JPanel trueFalseCard() {
        JPanel card = new JPanel(new GridLayout(6, 1, 5, 5));
        card.add(new JLabel("Correct answer"));
        ButtonGroup group = new ButtonGroup();
        group.add(isTrue);
        group.add(isFalse);
        card.add(isTrue);
        card.add(isFalse);
        return card;
    }

    /** Builds the object; the constructors reject bad data. */
    private Question createQuestion() {
        switch (type.getChoice()) {
            case WORD:
                return new WordQuestion(text.getText(), wordAnswer.getText());
            case TRUE_FALSE:
                return new TrueFalseQuestion(text.getText(), isTrue.isSelected());
            default:
                List<String> filled = new ArrayList<>();
                int right = -1;
                for (int i = 0; i < OPTION_FIELDS; i++) {
                    if (!options[i].getText().isBlank()) {
                        if (correct[i].isSelected()) {
                            right = filled.size();
                        }
                        filled.add(options[i].getText().trim());
                    }
                }
                return new MultipleChoiceQuestion(text.getText(), filled, right);
        }
    }

    private void addQuestion() {
        try {
            questions.add(createQuestion());
        } catch (IllegalArgumentException e) {
            message(e.getMessage());
            return;
        }
        text.setText("");
        wordAnswer.setText("");
        for (JTextField option : options) {
            option.setText("");
        }
        showProgress();
        if (questions.size() == needed) {
            offerToSave();
            listener.done(questions);
        }
    }

    private void showProgress() {
        progress.setText("Question " + (questions.size() + 1) + " of " + needed);
    }

    private void offerToSave() {
        String name = JOptionPane.showInputDialog(this,
                "Save these as a pack? Type a name, or press Cancel.");
        if (GameFiles.isSimpleName(name)) {
            try {
                new QuestionLoader().save(GameFiles.pack(name), questions);
            } catch (IOException e) {
                message("Cannot save: " + e.getMessage());
            }
        }
    }

    private void loadPack() {
        String name = JOptionPane.showInputDialog(this, "Pack name:");
        if (!GameFiles.isSimpleName(name)) {
            return;
        }
        try {
            List<Question> pack = new QuestionLoader().load(GameFiles.pack(name));
            if (pack.size() < needed) {
                message("That pack has " + pack.size() + " questions, you need " + needed + ".");
            } else {
                listener.done(pack.subList(0, needed));
            }
        } catch (IOException e) {
            message("No pack called " + name);
        } catch (CorruptedFileException e) {
            message("Damaged file. " + e.getMessage());
        }
    }

    private void message(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
