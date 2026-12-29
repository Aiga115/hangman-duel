package hangman.gui;

import hangman.exceptions.CorruptedFileException;
import hangman.mode.ClassicMode;
import hangman.mode.GameMode;
import hangman.mode.SurvivalMode;
import hangman.mode.TimedMode;
import hangman.player.ComputerPlayer;
import hangman.player.Difficulty;
import hangman.player.HumanPlayer;
import hangman.player.Player;
import hangman.rule.Rule;
import hangman.rule.RuleBook;
import hangman.rule.StarterRules;
import hangman.storage.GameFiles;
import hangman.storage.RuleLoader;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.Random;

/** Players, game mode and rules. */
public class SetupPanel extends JPanel {
    /** Called when the player presses Start. */
    public interface Listener {
        void start(GameSettings settings);
    }

    private final JTextField firstName = new JTextField("Player 1");
    private final JTextField secondName = new JTextField("Player 2");
    private final JCheckBox computer = new JCheckBox("Play against the computer");
    private final LabeledCombo<Difficulty> difficulty =
            new LabeledCombo<>(Difficulty.values(), d -> d.name().toLowerCase());
    private final LabeledCombo<GameMode> mode = new LabeledCombo<>(
            new GameMode[] {new ClassicMode(), new TimedMode(), new SurvivalMode()},
            GameMode::getDescription);
    private final JSpinner count = new JSpinner(new SpinnerNumberModel(2, 1, 5, 1));
    private final JTextArea ruleList = new JTextArea();
    private RuleBook rules = StarterRules.classic();

    public SetupPanel(Listener listener) {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("First player"));
        form.add(firstName);
        form.add(new JLabel("Second player"));
        form.add(secondName);
        form.add(computer);
        form.add(difficulty);
        form.add(new JLabel("Game mode"));
        form.add(mode);
        form.add(new JLabel("Questions for each player"));
        form.add(count);
        difficulty.setEnabled(false);
        computer.addActionListener(e -> {
            difficulty.setEnabled(computer.isSelected());
            secondName.setEnabled(!computer.isSelected());
        });
        add(form, BorderLayout.NORTH);

        ruleList.setEditable(false);
        ruleList.setLineWrap(true);
        ruleList.setWrapStyleWord(true);
        JScrollPane scroll = new JScrollPane(ruleList);
        scroll.setBorder(BorderFactory.createTitledBorder("Rules of this duel"));
        add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(button("Classic rules", () -> setRules(StarterRules.classic())));
        buttons.add(button("Streak rules", () -> setRules(StarterRules.streak())));
        buttons.add(button("No rules", () -> setRules(new RuleBook())));
        buttons.add(button("New rule...", this::newRule));
        buttons.add(button("Load rules...", this::loadRules));
        buttons.add(button("Save rules...", this::saveRules));
        buttons.add(button("Start", () -> start(listener)));
        add(buttons, BorderLayout.SOUTH);
        showRules();
    }

    private JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    private void setRules(RuleBook book) {
        rules = book;
        showRules();
    }

    private void showRules() {
        StringBuilder sb = new StringBuilder();
        for (Rule rule : rules.getRules()) {
            sb.append("- ").append(rule.describe()).append('\n');
        }
        ruleList.setText(sb.length() == 0 ? "No rules yet: nobody can score." : sb.toString());
    }

    private void newRule() {
        Rule rule = new RuleBuilderDialog(this).ask();
        if (rule != null) {
            rules.add(rule);
            showRules();
        }
    }

    private void loadRules() {
        String name = JOptionPane.showInputDialog(this, "Name of the saved rules:");
        if (!GameFiles.isSimpleName(name)) {
            return;
        }
        try {
            RuleBook book = new RuleBook();
            new RuleLoader().load(GameFiles.rules(name)).forEach(book::add);
            setRules(book);
        } catch (IOException e) {
            message("No saved rules called " + name);
        } catch (CorruptedFileException e) {
            message("Damaged file. " + e.getMessage());
        }
    }

    private void saveRules() {
        String name = JOptionPane.showInputDialog(this, "Save as (letters, digits, - and _):");
        if (!GameFiles.isSimpleName(name)) {
            return;
        }
        try {
            new RuleLoader().save(GameFiles.rules(name), rules.getRules());
            message("Saved.");
        } catch (IOException e) {
            message("Cannot save: " + e.getMessage());
        }
    }

    private void start(Listener listener) {
        try {
            GameMode chosen = mode.getChoice();
            Player first = new HumanPlayer(firstName.getText(), chosen.getMaxWrong());
            Player second = computer.isSelected()
                    ? new ComputerPlayer(chosen.getMaxWrong(),
                            difficulty.getChoice().getSkill(), new Random())
                    : new HumanPlayer(secondName.getText(), chosen.getMaxWrong());
            int questions = (Integer) count.getValue();
            listener.start(new GameSettings(first, second, questions, rules, chosen));
        } catch (IllegalArgumentException e) {
            message(e.getMessage());
        }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text);
    }
}
