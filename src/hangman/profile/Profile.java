package hangman.profile;

/** The statistics of one player across many duels. */
public class Profile {
    private final String name;
    private int games;
    private int wins;
    private int bestScore;

    public Profile(String name) {
        this(name, 0, 0, 0);
    }

    public Profile(String name, int games, int wins, int bestScore) {
        if (name == null || name.isBlank() || games < 0 || wins < 0 || wins > games
                || bestScore < 0) {
            throw new IllegalArgumentException("Impossible profile values");
        }
        this.name = name;
        this.games = games;
        this.wins = wins;
        this.bestScore = bestScore;
    }

    public void addGame(boolean won, int score) {
        games++;
        if (won) {
            wins++;
        }
        bestScore = Math.max(bestScore, score);
    }

    public String getName() {
        return name;
    }

    public int getGames() {
        return games;
    }

    public int getWins() {
        return wins;
    }

    public int getBestScore() {
        return bestScore;
    }

    public String describe() {
        return name + ": " + games + " games, " + wins + " wins, best score " + bestScore;
    }
}
