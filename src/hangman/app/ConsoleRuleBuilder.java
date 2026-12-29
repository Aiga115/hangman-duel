package hangman.app;

import hangman.exceptions.InvalidRuleException;
import hangman.model.QuestionType;
import hangman.rule.*;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Menus that let a player put a new rule together from parts. */
public class ConsoleRuleBuilder {
    private final ConsoleInput input;

    public ConsoleRuleBuilder(ConsoleInput input) {
        this.input = input;
    }

    public Rule buildRule() throws InvalidRuleException {
        System.out.println();
        Trigger trigger = choose("WHEN", Trigger.values(), Trigger::getLabel);
        Condition condition = readCondition();

        List<Action> actions = new ArrayList<>();
        do {
            actions.add(readAction());
        } while (input.readNumber("Another action? 1 yes, 2 no: ", 1, 2) == 1);

        return new Rule(trigger, condition, actions);
    }

    /** Calls itself for NOT, AND and OR, so conditions can be any size. */
    private Condition readCondition() {
        int kind = input.readNumber(
                "IF: 1 always, 2 compare a number, 3 question type, 4 NOT ...: ", 1, 4);
        Condition condition;
        if (kind == 1) {
            condition = new Always();
        } else if (kind == 2) {
            Fact fact = choose("Which number", Fact.values(), Fact::getLabel);
            Operator operator = choose("Compare", Operator.values(), Operator::getSymbol);
            condition = new Comparison(fact, operator, input.readNumber("Value: ", 0, 1000));
        } else if (kind == 3) {
            condition = new QuestionTypeIs(
                    choose("Type", QuestionType.values(), type -> type.name().toLowerCase()));
        } else {
            condition = new Not(readCondition());
        }

        int more = input.readNumber("Join with another condition? 1 no, 2 AND, 3 OR: ", 1, 3);
        if (more == 2) {
            return new And(condition, readCondition());
        }
        if (more == 3) {
            return new Or(condition, readCondition());
        }
        return condition;
    }

    private Action readAction() throws InvalidRuleException {
        int kind = input.readNumber("THEN: 1 add points, 2 lose points, 3 add pieces, "
                + "4 remove pieces, 5 steal points, 6 give a hint: ", 1, 6);
        if (kind == 6) {
            return new RevealHint();
        }
        int amount = input.readNumber("How many: ", 1, 1000);
        return switch (kind) {
            case 1 -> new AddPoints(amount);
            case 2 -> new LosePoints(amount);
            case 3 -> new AddPieces(amount);
            case 4 -> new RemovePieces(amount);
            default -> new StealPoints(amount);
        };
    }

    /** A numbered menu for any list of choices. */
    private <T> T choose(String title, T[] choices, Function<T, String> label) {
        for (int i = 0; i < choices.length; i++) {
            System.out.println((i + 1) + ") " + label.apply(choices[i]));
        }
        return choices[input.readNumber(title + ": ", 1, choices.length) - 1];
    }
}
