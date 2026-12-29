package hangman.storage;

import hangman.exceptions.CorruptedFileException;
import hangman.model.MultipleChoiceQuestion;
import hangman.model.Question;
import hangman.model.TrueFalseQuestion;
import hangman.model.WordQuestion;

import java.util.Arrays;
import java.util.List;

/** Question packs, for example: WORD|Capital of Italy?|rome */
public class QuestionLoader extends TextFileLoader<Question> {
    @Override
    protected String format(Question question) {
        return String.join(SEPARATOR, question.toFields());
    }

    @Override
    protected Question parse(String line) throws CorruptedFileException {
        String[] parts = split(line);
        if (parts.length < 3) {
            throw new CorruptedFileException("Too few parts");
        }
        String text = parts[1];
        switch (parts[0]) {
            case "WORD":
                return new WordQuestion(text, parts[2]);
            case "TF":
                if (!parts[2].equals("true") && !parts[2].equals("false")) {
                    throw new CorruptedFileException("Expected true or false");
                }
                return new TrueFalseQuestion(text, Boolean.parseBoolean(parts[2]));
            case "CHOICE":
                List<String> options = Arrays.asList(parts).subList(3, parts.length);
                return new MultipleChoiceQuestion(text, options, Integer.parseInt(parts[2]));
            default:
                throw new CorruptedFileException("Unknown question type " + parts[0]);
        }
    }
}
