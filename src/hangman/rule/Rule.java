package hangman.rule;

import hangman.exceptions.InvalidRuleException;

import java.util.List;

/** WHEN trigger, IF condition, THEN actions. Built while the game runs. */
public class Rule {
    private final Trigger trigger;
    private final Condition condition;
    private final List<Action> actions;

    public Rule(Trigger trigger, Condition condition, List<Action> actions)
            throws InvalidRuleException {
        if (trigger == null || condition == null || actions == null || actions.isEmpty()) {
            throw new InvalidRuleException("A rule needs a moment, a condition and an action");
        }
        this.trigger = trigger;
        this.condition = condition;
        this.actions = List.copyOf(actions);
    }

    public Trigger getTrigger() {
        return trigger;
    }

    public Condition getCondition() {
        return condition;
    }

    public List<Action> getActions() {
        return actions;
    }

    public boolean appliesTo(Trigger happened, GameContext context) {
        return trigger == happened && condition.test(context);
    }

    public void execute(GameContext context) {
        for (Action action : actions) {
            action.execute(context);
        }
    }

    public String describe() {
        StringBuilder sb = new StringBuilder("WHEN " + trigger.getLabel()
                + " IF " + condition.describe() + " THEN ");
        for (int i = 0; i < actions.size(); i++) {
            sb.append(i == 0 ? "" : ", ").append(actions.get(i).describe());
        }
        return sb.toString();
    }
}
