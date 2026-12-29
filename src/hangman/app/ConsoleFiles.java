package hangman.app;

import hangman.exceptions.CorruptedFileException;
import hangman.profile.Profile;
import hangman.storage.Loader;
import hangman.storage.ProfileLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Where files are kept, and the console messages when something goes wrong. */
public class ConsoleFiles {
    private static final Path PROFILES = Path.of("data", "profiles.txt");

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
            // only simple names, so a name can never point to another folder
            if (name.matches("[A-Za-z0-9_-]+")) {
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
    public void updateProfiles(List<String> names, List<Boolean> won, List<Integer> scores) {
        ProfileLoader loader = new ProfileLoader();
        List<Profile> profiles = new ArrayList<>();
        if (Files.exists(PROFILES)) {
            try {
                profiles = loader.load(PROFILES);
            } catch (IOException | CorruptedFileException e) {
                // do not overwrite a file we could not read
                System.out.println("Statistics not updated. " + e.getMessage());
                return;
            }
        }
        for (int i = 0; i < names.size(); i++) {
            Profile profile = find(profiles, names.get(i));
            profile.addGame(won.get(i), scores.get(i));
            System.out.println(profile.describe());
        }
        save(loader, PROFILES, profiles);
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
