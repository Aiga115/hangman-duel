package hangman.storage;

import hangman.exceptions.CorruptedFileException;
import hangman.profile.Profile;

/** One profile per line: name|games|wins|bestScore */
public class ProfileLoader extends TextFileLoader<Profile> {
    @Override
    protected String format(Profile profile) {
        return String.join(SEPARATOR, profile.getName(), String.valueOf(profile.getGames()),
                String.valueOf(profile.getWins()), String.valueOf(profile.getBestScore()));
    }

    @Override
    protected Profile parse(String line) throws CorruptedFileException {
        String[] parts = split(line);
        if (parts.length != 4) {
            throw new CorruptedFileException("Expected 4 parts");
        }
        return new Profile(parts[0], Integer.parseInt(parts[1]),
                Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
    }
}
