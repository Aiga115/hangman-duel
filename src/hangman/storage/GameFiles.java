package hangman.storage;

import java.nio.file.Path;

/** Where the game keeps its files. Used by the console and by the window. */
public final class GameFiles {
    public static final Path PROFILES = Path.of("data", "profiles.txt");
    public static final Path STARTER_PACK = Path.of("packs", "general.txt");

    private GameFiles() {
    }

    /** Only simple names, so a name can never point to another folder. */
    public static boolean isSimpleName(String name) {
        return name != null && name.matches("[A-Za-z0-9_-]+");
    }

    public static Path pack(String name) {
        return Path.of("packs", name + ".txt");
    }

    public static Path rules(String name) {
        return Path.of("data", "rules", name + ".txt");
    }
}
