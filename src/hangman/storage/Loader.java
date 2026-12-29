package hangman.storage;

import hangman.exceptions.CorruptedFileException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Saves and loads a list of any kind of item. */
public interface Loader<T> {
    List<T> load(Path file) throws IOException, CorruptedFileException;

    void save(Path file, List<T> items) throws IOException;
}
