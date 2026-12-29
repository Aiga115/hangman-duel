package hangman.gui;

import hangman.exceptions.CorruptedFileException;
import hangman.game.Duel;
import hangman.model.Question;
import hangman.player.ComputerPlayer;
import hangman.player.Player;
import hangman.storage.GameFiles;
import hangman.storage.QuestionLoader;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** The one window. It swaps screens: setup, writing questions, playing. */
public class GameWindow extends JFrame {
    public GameWindow() {
        super("Hangman Duel");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);
        showSetup();
    }

    public void showSetup() {
        show(new SetupPanel(this::writeQuestions));
    }

    /** First the first player writes for the second, then the other way round. */
    private void writeQuestions(GameSettings settings) {
        askAuthor(settings, settings.first(), settings.second(), forSecond -> {
            if (settings.second() instanceof ComputerPlayer) {
                startComputerDuel(settings, forSecond);
            } else {
                askAuthor(settings, settings.second(), settings.first(),
                        forFirst -> startDuel(settings, forFirst, forSecond));
            }
        });
    }

    private void askAuthor(GameSettings settings, Player author, Player guesser,
                           QuestionEditorPanel.Listener done) {
        show(new JPanel());     // hide the previous author's screen first
        String warning = guesser instanceof ComputerPlayer
                ? "" : "\n" + guesser.getName() + ", please look away.";
        JOptionPane.showMessageDialog(this,
                author.getName() + " writes questions for " + guesser.getName() + "." + warning);
        show(new QuestionEditorPanel(author, guesser, settings.questionCount(), done));
    }

    private void startComputerDuel(GameSettings settings, List<Question> forSecond) {
        try {
            List<Question> pack = new ArrayList<>(new QuestionLoader().load(GameFiles.STARTER_PACK));
            if (pack.size() < settings.questionCount()) {
                throw new IllegalStateException("The starter pack has too few questions");
            }
            Collections.shuffle(pack);
            startDuel(settings, pack.subList(0, settings.questionCount()), forSecond);
        } catch (IOException | CorruptedFileException | IllegalStateException e) {
            JOptionPane.showMessageDialog(this, "Cannot load packs/general.txt. "
                    + "Start the game from the project folder.\n" + e.getMessage());
            showSetup();
        }
    }

    private void startDuel(GameSettings settings, List<Question> forFirst,
                           List<Question> forSecond) {
        Duel duel = new Duel(settings.first(), forFirst, settings.second(), forSecond,
                settings.rules(), settings.mode(), new Random());
        show(new GamePanel(duel, settings, this::showSetup));
    }

    private void show(JPanel screen) {
        setContentPane(screen);
        revalidate();
        repaint();
    }
}
