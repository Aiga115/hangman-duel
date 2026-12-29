package hangman.app;

import java.util.NoSuchElementException;
import java.util.Scanner;

/** All keyboard reading in one place. */
public class ConsoleInput {
    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Shows the prompt and returns the line. Throws if the input was closed. */
    public String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Input closed");
        }
        return scanner.nextLine().trim();
    }

    /** Asks again until the user types a whole number from min to max. */
    public int readNumber(String prompt, int min, int max) {
        while (true) {
            try {
                int number = Integer.parseInt(readLine(prompt));
                if (number >= min && number <= max) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // not a number: fall through to the message below
            }
            System.out.println("Please type a number from " + min + " to " + max + ".");
        }
    }
}
