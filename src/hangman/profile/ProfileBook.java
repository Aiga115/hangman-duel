package hangman.profile;

import hangman.exceptions.CorruptedFileException;
import hangman.player.Player;
import hangman.storage.ProfileLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Keeps the statistics file up to date. */
public class ProfileBook {
    private final Path file;
    private final ProfileLoader loader = new ProfileLoader();

    public ProfileBook(Path file) {
        this.file = file;
    }

    /**
     * Adds one finished duel for each player and returns their profiles.
     * A damaged file throws before anything is written.
     */
    public List<Profile> record(List<Player> players, Player winner)
            throws IOException, CorruptedFileException {
        List<Profile> all = new ArrayList<>();
        if (Files.exists(file)) {
            all = loader.load(file);
        }
        List<Profile> updated = new ArrayList<>();
        for (Player player : players) {
            Profile profile = find(all, player.getName());
            profile.addGame(player == winner, player.getScore());
            updated.add(profile);
        }
        loader.save(file, all);
        return updated;
    }

    private Profile find(List<Profile> profiles, String name) {
        for (Profile profile : profiles) {
            if (profile.getName().equalsIgnoreCase(name)) {
                return profile;
            }
        }
        Profile created = new Profile(name);
        profiles.add(created);
        return created;
    }
}
