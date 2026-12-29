package hangman.event;

import hangman.rule.RuleBook;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/** Processes events one by one, first in, first out. */
public class EventEngine {
    private final Queue<GameEvent> queue = new ArrayDeque<>();
    private final List<String> log = new ArrayList<>();
    private final RuleBook rules;

    public EventEngine(RuleBook rules) {
        this.rules = rules;
    }

    public void post(GameEvent event) {
        queue.add(event);
    }

    public void addMessage(String message) {
        log.add(message);
    }

    /** Runs until the queue is empty. An event may post further events. */
    public void run() {
        while (!queue.isEmpty()) {
            GameEvent event = queue.remove();
            event.apply(this);
            rules.fire(event.trigger(), event.getContext(), log);
        }
    }

    /** Returns the messages collected so far and forgets them. */
    public List<String> takeLog() {
        List<String> messages = List.copyOf(log);
        log.clear();
        return messages;
    }
}
