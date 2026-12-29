package hangman.player;

/** How often the computer is right. */
public enum Difficulty {
    EASY(0.3), MEDIUM(0.6), HARD(0.85);

    private final double skill;

    Difficulty(double skill) {
        this.skill = skill;
    }

    public double getSkill() {
        return skill;
    }
}
