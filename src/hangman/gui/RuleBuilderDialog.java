package hangman.gui;

import hangman.exceptions.InvalidRuleException;
import hangman.rule.Action;
import hangman.rule.Rule;
import hangman.rule.Trigger;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;

/** The WHEN / IF / THEN form. */
public class RuleBuilderDialog extends JDialog {
    private final LabeledCombo<Trigger> trigger =
            new LabeledCombo<>(Trigger.values(), Trigger::getLabel);
    private final List<ActionRow> actionRows = new ArrayList<>();
    private final JPanel actions = new JPanel();
    private final ConditionPanel condition;
    private Rule result;

    public RuleBuilderDialog(JComponent parent) {
        // modal: the rest of the game waits until this window is closed
        super(SwingUtilities.getWindowAncestor(parent), "New rule",
                ModalityType.APPLICATION_MODAL);
        condition = new ConditionPanel(this::revalidate);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(titled("WHEN", trigger));
        form.add(titled("IF", condition));
        actions.setLayout(new BoxLayout(actions, BoxLayout.Y_AXIS));
        form.add(titled("THEN", actions));
        addActionRow();

        JButton another = new JButton("Another action");
        another.addActionListener(e -> addActionRow());
        JButton create = new JButton("Create rule");
        create.addActionListener(e -> create());
        JPanel buttons = new JPanel();
        buttons.add(another);
        buttons.add(create);

        // NORTH keeps every row at its natural height instead of stretching it
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(form, BorderLayout.NORTH);
        add(new JScrollPane(holder), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        setSize(650, 500);
        setLocationRelativeTo(parent);
    }

    /** Shows the dialog and returns the new rule, or null if it was closed. */
    public Rule ask() {
        setVisible(true);
        return result;
    }

    private JPanel titled(String title, JComponent content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content);
        return panel;
    }

    private void addActionRow() {
        ActionRow row = new ActionRow();
        actionRows.add(row);
        actions.add(row);
        actions.revalidate();
    }

    private void create() {
        try {
            List<Action> chosen = new ArrayList<>();
            for (ActionRow row : actionRows) {
                chosen.add(row.toAction());
            }
            result = new Rule(trigger.getChoice(), condition.toCondition(), chosen);
            dispose();
        } catch (InvalidRuleException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
