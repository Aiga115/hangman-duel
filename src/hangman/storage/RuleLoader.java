package hangman.storage;

import hangman.exceptions.CorruptedFileException;
import hangman.exceptions.InvalidRuleException;
import hangman.model.QuestionType;
import hangman.rule.*;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;

/**
 * One rule per line: trigger|condition|action|action...
 * A condition is written operator first, for example:
 * AND COMPARE STREAK GREATER 1 TYPE TRUE_FALSE
 */
public class RuleLoader extends TextFileLoader<Rule> {
    @Override
    protected String format(Rule rule) {
        List<String> parts = new ArrayList<>();
        parts.add(rule.getTrigger().name());
        parts.add(rule.getCondition().toCode());
        for (Action action : rule.getActions()) {
            parts.add(action.toCode());
        }
        return String.join(SEPARATOR, parts);
    }

    @Override
    protected Rule parse(String line) throws CorruptedFileException {
        String[] parts = split(line);
        if (parts.length < 3) {
            throw new CorruptedFileException("A rule needs a moment, a condition and an action");
        }
        Queue<String> words = new ArrayDeque<>(Arrays.asList(parts[1].split(" ")));
        Condition condition = readCondition(words);
        if (!words.isEmpty()) {
            throw new CorruptedFileException("Extra words after the condition");
        }
        try {
            List<Action> actions = new ArrayList<>();
            for (int i = 2; i < parts.length; i++) {
                actions.add(readAction(parts[i]));
            }
            return new Rule(Trigger.valueOf(parts[0]), condition, actions);
        } catch (InvalidRuleException e) {
            throw new CorruptedFileException(e.getMessage(), e);
        }
    }

    /** Takes words from the front; calls itself for NOT, AND and OR. */
    private Condition readCondition(Queue<String> words) throws CorruptedFileException {
        String word = next(words);
        switch (word) {
            case "ALWAYS":
                return new Always();
            case "COMPARE":
                return new Comparison(Fact.valueOf(next(words)),
                        Operator.valueOf(next(words)), Integer.parseInt(next(words)));
            case "TYPE":
                return new QuestionTypeIs(QuestionType.valueOf(next(words)));
            case "NOT":
                return new Not(readCondition(words));
            case "AND":
                return new And(readCondition(words), readCondition(words));
            case "OR":
                return new Or(readCondition(words), readCondition(words));
            default:
                throw new CorruptedFileException("Unknown condition " + word);
        }
    }

    private String next(Queue<String> words) throws CorruptedFileException {
        String word = words.poll();
        if (word == null) {
            throw new CorruptedFileException("The condition ends too early");
        }
        return word;
    }

    private Action readAction(String text) throws CorruptedFileException, InvalidRuleException {
        String[] words = text.split(" ");
        if (words[0].equals("HINT")) {
            return new RevealHint();
        }
        if (words.length != 2) {
            throw new CorruptedFileException("Bad action " + text);
        }
        int amount = Integer.parseInt(words[1]);
        switch (words[0]) {
            case "ADD_POINTS":
                return new AddPoints(amount);
            case "LOSE_POINTS":
                return new LosePoints(amount);
            case "ADD_PIECES":
                return new AddPieces(amount);
            case "REMOVE_PIECES":
                return new RemovePieces(amount);
            case "STEAL_POINTS":
                return new StealPoints(amount);
            default:
                throw new CorruptedFileException("Unknown action " + words[0]);
        }
    }
}
