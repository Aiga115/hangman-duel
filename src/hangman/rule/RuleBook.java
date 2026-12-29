package hangman.rule;

import java.util.ArrayList;
import java.util.List;

/** All the rules of one duel, checked in the order they were added. */
public class RuleBook {
    private final List<Rule> rules = new ArrayList<>();

    public void add(Rule rule) {
        rules.add(rule);
    }

    public List<Rule> getRules() {
        return List.copyOf(rules);
    }

    /** Runs every rule that applies and writes each one into the log. */
    public void fire(Trigger happened, GameContext context, List<String> log) {
        for (Rule rule : rules) {
            if (rule.appliesTo(happened, context)) {
                rule.execute(context);
                log.add("Rule for " + context.getPlayer().getName() + ": " + rule.describe());
            }
        }
    }
}
