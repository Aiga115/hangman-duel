package hangman.gui;

import hangman.bonus.Bonus;
import hangman.exceptions.CorruptedFileException;
import hangman.exceptions.InvalidInputException;
import hangman.game.AnswerResult;
import hangman.game.Duel;
import hangman.model.Question;
import hangman.player.ComputerPlayer;
import hangman.player.Player;
import hangman.profile.Profile;
import hangman.profile.ProfileBook;
import hangman.storage.GameFiles;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;

/** The duel itself. It only shows the Duel and passes clicks to it. */
public class GamePanel extends JPanel {
    private static final int TICK_MILLIS = 200;
    private static final int COMPUTER_DELAY_MILLIS = 1200;

    private final Duel duel;
    private final GameSettings settings;
    private final Runnable newGame;
    private final HangmanDrawing firstDrawing;
    private final HangmanDrawing secondDrawing;
    private final JLabel title = new JLabel("", SwingConstants.CENTER);
    private final JLabel clock = new JLabel("", SwingConstants.CENTER);
    private final JPanel answerArea = new JPanel(new BorderLayout());
    private final JPanel bonusArea = new JPanel();
    private final JTextArea log = new JTextArea(8, 40);
    private final Timer timer = new Timer(TICK_MILLIS, e -> tick());
    private long questionStart;

    public GamePanel(Duel duel, GameSettings settings, Runnable newGame) {
        super(new BorderLayout(10, 10));
        this.duel = duel;
        this.settings = settings;
        this.newGame = newGame;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bonusArea.setLayout(new GridLayout(0, 1, 3, 3));

        firstDrawing = new HangmanDrawing(settings.first());
        secondDrawing = new HangmanDrawing(settings.second());
        add(firstDrawing, BorderLayout.WEST);
        add(secondDrawing, BorderLayout.EAST);

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.add(title);
        header.add(clock);
        JPanel middle = new JPanel(new BorderLayout(5, 5));
        middle.add(header, BorderLayout.NORTH);
        middle.add(answerArea, BorderLayout.CENTER);
        middle.add(bonusArea, BorderLayout.SOUTH);
        add(middle, BorderLayout.CENTER);

        log.setEditable(false);
        log.setLineWrap(true);
        log.setWrapStyleWord(true);
        add(new JScrollPane(log), BorderLayout.SOUTH);

        refresh(true);
    }

    /** Stops the clock if the screen is removed. */
    @Override
    public void removeNotify() {
        timer.stop();
        super.removeNotify();
    }

    /** Redraws everything from the current state of the duel. */
    private void refresh(boolean restartClock) {
        duel.takeMessages().forEach(this::write);
        firstDrawing.repaint();
        secondDrawing.repaint();
        answerArea.removeAll();
        bonusArea.removeAll();

        if (duel.isOver()) {
            finish();
        } else {
            Player player = duel.getCurrentPlayer();
            Question question = duel.getCurrentQuestion();
            title.setText("<html><center>" + escape(player.getName()) + "'s turn<br><b>"
                    + escape(question.getText()) + "</b></center></html>");
            if (restartClock) {
                questionStart = System.nanoTime();
            }
            if (player instanceof ComputerPlayer computer) {
                timer.stop();
                clock.setText("The computer is thinking...");
                playLater(computer, question);
            } else {
                answerArea.add(AnswerPanel.forQuestion(question, this::answer));
                showBonuses(player);
                clock.setText("");
                timer.start();
            }
        }
        revalidate();
        repaint();
    }

    private void showBonuses(Player player) {
        List<Bonus> bonuses = player.getBonuses();
        for (int i = 0; i < bonuses.size(); i++) {
            int index = i;      // a lambda may only use a variable that never changes
            JButton button = new JButton(bonuses.get(i).getName());
            button.addActionListener(e -> {
                if (duel.useBonus(index)) {
                    write(player.getName() + " used a bonus.");
                    refresh(false);
                } else {
                    write("That bonus cannot be used on this question.");
                }
            });
            bonusArea.add(button);
        }
    }

    private void answer(String input) {
        Player player = duel.getCurrentPlayer();
        try {
            double seconds = (System.nanoTime() - questionStart) / 1e9;
            AnswerResult result = duel.submit(input, seconds);
            write(player.getName() + ": " + switch (result) {
                case CORRECT -> "correct!";
                case WRONG -> "wrong!";
                case TOO_LATE -> "too slow! One piece added.";
            });
            refresh(true);
        } catch (InvalidInputException e) {
            write(e.getMessage());
        }
    }

    /** Runs on each tick: in timed mode, running out of time counts at once. */
    private void tick() {
        double seconds = (System.nanoTime() - questionStart) / 1e9;
        clock.setText((int) seconds + " s");
        if (settings.mode().isTooLate(seconds)) {
            answer("");     // a late answer is never looked at
        }
    }

    private void playLater(ComputerPlayer computer, Question question) {
        Timer delay = new Timer(COMPUTER_DELAY_MILLIS, e -> {
            if (!isShowing()) {
                return;
            }
            String input = computer.chooseAnswer(question);
            write("Computer answers: " + input);
            questionStart = System.nanoTime();
            answer(input);
        });
        delay.setRepeats(false);
        delay.start();
    }

    private void finish() {
        timer.stop();
        clock.setText("");
        String outcome = duel.getWinner()
                .map(winner -> winner.getName() + " wins!")
                .orElse("It is a draw.");
        title.setText(outcome);
        write(outcome);
        saveStatistics();

        JButton again = new JButton("New game");
        again.addActionListener(e -> newGame.run());
        JPanel holder = new JPanel();
        holder.add(again);
        answerArea.add(holder);
    }

    private void saveStatistics() {
        List<Player> humans = settings.second() instanceof ComputerPlayer
                ? List.of(settings.first())
                : List.of(settings.first(), settings.second());
        try {
            ProfileBook book = new ProfileBook(GameFiles.PROFILES);
            for (Profile profile : book.record(humans, duel.getWinner().orElse(null))) {
                write(profile.describe());
            }
        } catch (IOException | CorruptedFileException e) {
            write("Statistics not updated. " + e.getMessage());
        }
    }

    private void write(String line) {
        log.append(line + "\n");
        log.setCaretPosition(log.getDocument().getLength());    // scroll to the end
    }

    /** Player text must not be read as HTML. */
    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;");
    }
}
