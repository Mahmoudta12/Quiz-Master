package quizapp.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Arc2D;

/** Circular progress ring that animates up to the final percentage. */
public class ScoreRing extends JComponent {
    private final double target;
    private final Color color;
    private final String caption;
    private double shown;

    public ScoreRing(double percent, Color color, String caption) {
        this.target = Math.max(0, Math.min(100, percent));
        this.color = color;
        this.caption = caption;
        setPreferredSize(new Dimension(190, 190));
        Timer t = new Timer(14, null);
        t.addActionListener(e -> {
            shown = Math.min(target, shown + Math.max(1.2, target / 45));
            repaint();
            if (shown >= target) {
                t.stop();
            }
        });
        t.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int size = Math.min(getWidth(), getHeight()) - 24;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;
        g2.setStroke(new BasicStroke(14f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(0xE5E7EB));
        g2.drawOval(x, y, size, size);
        g2.setColor(color);
        g2.draw(new Arc2D.Double(x, y, size, size, 90, -360 * shown / 100.0, Arc2D.OPEN));

        String pct = Math.round(shown) + "%";
        g2.setColor(Theme.TEXT);
        g2.setFont(Theme.font(Font.BOLD, 38));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(pct, (getWidth() - fm.stringWidth(pct)) / 2, getHeight() / 2 + 8);
        g2.setColor(Theme.MUTED);
        g2.setFont(Theme.font(Font.PLAIN, 13));
        fm = g2.getFontMetrics();
        g2.drawString(caption, (getWidth() - fm.stringWidth(caption)) / 2, getHeight() / 2 + 32);
        g2.dispose();
    }
}
