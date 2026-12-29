package hangman.app;

import hangman.exceptions.CorruptedFileException;
import hangman.player.Player;
import hangman.profile.Profile;
import hangman.profile.ProfileBook;
import hangman.storage.GameFiles;
import hangman.storage.Loader;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Where files are kept, and the console messages when something goes wrong. */
public class ConsoleFiles {
    private final ConsoleInput input;

    public ConsoleFiles(ConsoleInput input) {
        this.input = input;
    }

    /** Asks for a name; an empty answer means cancel and gives null. */
    public String askName(String prompt) {
        while (true) {
            String name = input.readLine(prompt);
            if (name.isEmpty()) {
                return null;
            }
            if (GameFiles.isSimpleName(name)) {
                return name;
            }
            System.out.println("Use only letters, digits, - and _.");
        }
    }

    /** Returns the items, or an empty list after saying what went wrong. */
    public <T> List<T> load(Loader<T> loader, Path file) {
        try {
            return loader.load(file);
        } catch (IOException e) {
            System.out.println("Cannot read " + file);
        } catch (CorruptedFileException e) {
            System.out.println("Damaged file. " + e.getMessage());
        }
        return List.of();
    }

    public <T> void save(Loader<T> loader, Path file, List<T> items) {
        try {
            loader.save(file, items);
            System.out.println("Saved to " + file);
        } catch (IOException e) {
            System.out.println("Cannot write " + file);
        }
    }

    /** Adds one finished duel to each human's statistics and prints them. */
    public void updateProfiles(List<Player> humans, Player winner) {
        try {
            for (Profile profile : new ProfileBook(GameFiles.PROFILES).record(humans, winner)) {
                System.out.println(profile.describe());
            }
        } catch (IOException | CorruptedFileException e) {
            System.out.println("Statistics not updated. " + e.getMessage());
        }
    }
}
