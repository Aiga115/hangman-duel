package hangman.gui;

import javax.swing.SwingUtilities;

/** Starts the window version of the game. */
public class GuiApp {
    public static void main(String[] args) {
        // Swing windows must be created on Swing's own thread
        SwingUtilities.invokeLater(() -> new GameWindow().setVisible(true));
    }
}
