package hangman.mode;

/** Every answer must come quickly. */
public class TimedMode extends GameMode {
    private static final int LIMIT_SECONDS = 15;

    @Override
    public String getDescription() {
        return "Timed: answer within " + LIMIT_SECONDS + " seconds";
    }

    @Override
    public boolean isTooLate(double seconds) {
        return seconds > LIMIT_SECONDS;
    }
}
