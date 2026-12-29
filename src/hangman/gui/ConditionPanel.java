package hangman.gui;

import hangman.model.QuestionType;
import hangman.rule.Always;
import hangman.rule.And;
import hangman.rule.Comparison;
import hangman.rule.Condition;
import hangman.rule.Fact;
import hangman.rule.Not;
import hangman.rule.Operator;
import hangman.rule.Or;
import hangman.rule.QuestionTypeIs;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.FlowLayout;

/**
 * Edits one condition. For NOT, AND and OR it contains more ConditionPanels,
 * so the screen has the same tree shape as the Condition objects it builds.
 */
public class ConditionPanel extends JPanel {
    private enum Kind { ALWAYS, COMPARE, QUESTION_TYPE, NOT, AND, OR }

    private final LabeledCombo<Kind> kind = new LabeledCombo<>(Kind.values(),
            k -> k.name().toLowerCase().replace('_', ' '));
    private final LabeledCombo<Fact> fact = new LabeledCombo<>(Fact.values(), Fact::getLabel);
    private final LabeledCombo<Operator> operator =
            new LabeledCombo<>(Operator.values(), Operator::getSymbol);
    private final JSpinner value = new JSpinner(new SpinnerNumberModel(1, 0, 1000, 1));
    private final LabeledCombo<QuestionType> type = new LabeledCombo<>(QuestionType.values(),
            t -> t.name().toLowerCase().replace('_', ' '));
    private final Runnable onResize;
    private ConditionPanel left;
    private ConditionPanel right;

    public ConditionPanel(Runnable onResize) {
        this.onResize = onResize;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEtchedBorder());
        kind.addActionListener(e -> rebuild());
        rebuild();
    }

    private void rebuild() {
        removeAll();
        left = null;
        right = null;

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(kind);
        Kind chosen = kind.getChoice();
        if (chosen == Kind.COMPARE) {
            row.add(fact);
            row.add(operator);
            row.add(value);
        } else if (chosen == Kind.QUESTION_TYPE) {
            row.add(type);
        }
        add(row);

        if (chosen == Kind.NOT || chosen == Kind.AND || chosen == Kind.OR) {
            left = new ConditionPanel(onResize);
            add(left);
        }
        if (chosen == Kind.AND || chosen == Kind.OR) {
            right = new ConditionPanel(onResize);
            add(right);
        }
        revalidate();
        onResize.run();
    }

    public Condition toCondition() {
        return switch (kind.getChoice()) {
            case ALWAYS -> new Always();
            case COMPARE -> new Comparison(fact.getChoice(), operator.getChoice(),
                    (Integer) value.getValue());
            case QUESTION_TYPE -> new QuestionTypeIs(type.getChoice());
            case NOT -> new Not(left.toCondition());
            case AND -> new And(left.toCondition(), right.toCondition());
            case OR -> new Or(left.toCondition(), right.toCondition());
        };
    }
}
