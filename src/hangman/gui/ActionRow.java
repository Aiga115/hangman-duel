package hangman.gui;

import hangman.exceptions.InvalidRuleException;
import hangman.rule.Action;
import hangman.rule.AddPieces;
import hangman.rule.AddPoints;
import hangman.rule.LosePoints;
import hangman.rule.RemovePieces;
import hangman.rule.RevealHint;
import hangman.rule.StealPoints;

import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.FlowLayout;

/** Edits one action of a rule. */
public class ActionRow extends JPanel {
    private enum Kind {
        ADD_POINTS, LOSE_POINTS, ADD_PIECES, REMOVE_PIECES, STEAL_POINTS, GIVE_HINT
    }

    private final LabeledCombo<Kind> kind = new LabeledCombo<>(Kind.values(),
            k -> k.name().toLowerCase().replace('_', ' '));
    private final JSpinner amount = new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1));

    public ActionRow() {
        super(new FlowLayout(FlowLayout.LEFT));
        add(kind);
        add(amount);
        kind.addActionListener(e -> amount.setVisible(kind.getChoice() != Kind.GIVE_HINT));
    }

    public Action toAction() throws InvalidRuleException {
        int number = (Integer) amount.getValue();
        return switch (kind.getChoice()) {
            case ADD_POINTS -> new AddPoints(number);
            case LOSE_POINTS -> new LosePoints(number);
            case ADD_PIECES -> new AddPieces(number);
            case REMOVE_PIECES -> new RemovePieces(number);
            case STEAL_POINTS -> new StealPoints(number);
            case GIVE_HINT -> new RevealHint();
        };
    }
}
