package hangman.gui;

import hangman.player.Player;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** The gallows and the figure of one player. */
public class HangmanDrawing extends JPanel {
    private static final int BODY_PARTS = 6;

    private final Player player;

    public HangmanDrawing(Player player) {
        this.player = player;
        setPreferredSize(new Dimension(180, 240));
    }

    /** Swing calls this whenever the panel must be drawn again. */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D pen = (Graphics2D) g.create();
        pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pen.setStroke(new BasicStroke(3));

        pen.drawString(player.getName(), 10, 18);
        pen.drawString("Pieces " + player.getWrongCount() + "/" + player.getMaxWrong()
                + "   Score " + player.getScore(), 10, 34);
        pen.drawLine(20, 220, 120, 220);     // ground
        pen.drawLine(45, 220, 45, 50);       // post
        pen.drawLine(45, 50, 120, 50);       // beam
        pen.drawLine(120, 50, 120, 70);      // rope

        // with fewer than 6 allowed pieces, one piece draws more than one part
        int parts = player.getWrongCount() * BODY_PARTS / player.getMaxWrong();
        if (parts >= 1) {
            pen.drawOval(105, 70, 30, 30);       // head
        }
        if (parts >= 2) {
            pen.drawLine(120, 100, 120, 155);    // body
        }
        if (parts >= 3) {
            pen.drawLine(120, 112, 95, 135);     // left arm
        }
        if (parts >= 4) {
            pen.drawLine(120, 112, 145, 135);    // right arm
        }
        if (parts >= 5) {
            pen.drawLine(120, 155, 100, 190);    // left leg
        }
        if (parts >= 6) {
            pen.drawLine(120, 155, 140, 190);    // right leg
        }
        pen.dispose();
    }
}
