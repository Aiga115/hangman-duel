package hangman.player;

import hangman.model.Question;

import java.util.Random;

/** Answers by chance: the higher the skill, the more often it is right. */
public class ComputerPlayer extends AbstractPlayer {
    private final double skill;
    private final Random random;

    public ComputerPlayer(int maxWrong, double skill, Random random) {
        super("Computer", maxWrong);
        if (skill < 0 || skill > 1) {
            throw new IllegalArgumentException("Skill must be from 0 to 1");
        }
        this.skill = skill;
        this.random = random;
    }

    /** Monte Carlo: a random draw decides if this answer will be a good one. */
    public String chooseAnswer(Question question) {
        boolean knows = random.nextDouble() < skill;
        return question.guess(knows, random);
    }
}
