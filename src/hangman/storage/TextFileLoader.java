package hangman.storage;

import hangman.exceptions.CorruptedFileException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * One item per line. This class does the file work; a subclass only says how
 * one item becomes a line and how a line becomes an item.
 */
public abstract class TextFileLoader<T> implements Loader<T> {
    protected static final String SEPARATOR = "|";

    protected abstract String format(T item);

    protected abstract T parse(String line) throws CorruptedFileException;

    /** Cuts a line at every | and keeps empty parts. */
    protected String[] split(String line) {
        return line.split("\\|", -1);
    }

    @Override
    public List<T> load(Path file) throws IOException, CorruptedFileException {
        List<T> items = new ArrayList<>();
        int number = 0;
        for (String line : Files.readAllLines(file)) {
            number++;
            if (line.isBlank()) {
                continue;
            }
            try {
                items.add(parse(line));
            } catch (IllegalArgumentException | CorruptedFileException e) {
                throw new CorruptedFileException(
                        file + ", line " + number + ": " + e.getMessage(), e);
            }
        }
        return items;
    }

    @Override
    public void save(Path file, List<T> items) throws IOException {
        List<String> lines = new ArrayList<>();
        for (T item : items) {
            lines.add(format(item));
        }
        if (file.getParent() != null) {
            Files.createDirectories(file.getParent());
        }
        Files.write(file, lines);
    }
}
