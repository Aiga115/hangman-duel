package hangman.mode;

import hangman.player.Player;

/** Fewer pieces, but every solved question gives one back. */
public class SurvivalMode extends GameMode {
    @Override
    public String getDescription() {
        return "Survival: 4 pieces, each solved question removes one";
    }

    @Override
    public int getMaxWrong() {
        return 4;
    }

    @Override
    public void onQuestionSolved(Player player) {
        if (player.getWrongCount() > 0) {
            player.heal(1);
        }
    }
}
