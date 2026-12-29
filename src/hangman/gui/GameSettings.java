package hangman.gui;

import hangman.mode.GameMode;
import hangman.player.Player;
import hangman.rule.RuleBook;

/** Everything chosen on the setup screen. A record is a small read-only class. */
public record GameSettings(Player first, Player second, int questionCount,
                           RuleBook rules, GameMode mode) {
}
