package scheduler.ui;

import scheduler.cpu.CpuResult;
import scheduler.cpu.GanttBlock;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Draws the Gantt chart on a time scale. Idle time is shown as a gray "Idle" bar. */
public class GanttChartPanel extends JPanel {
    private static final int LEFT = 20, TOP = 15, BAR_HEIGHT = 40;
    private static final Color[] COLORS = {
        new Color(0x8EC5FC), new Color(0xA8E6A3), new Color(0xFFD59E), new Color(0xF4A6A6),
        new Color(0xC9B6F2), new Color(0x9EE0DC), new Color(0xF7C6E0), new Color(0xD8E2A6)
    };

    private CpuResult result;
    private int unitWidth = 30;

    public GanttChartPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(600, 90));
    }

    public void setResult(CpuResult result) {
        this.result = result;
        if (result != null && result.totalTime() > 0) {
            // Scale: wide enough to read, but long schedules still fit with scrolling.
            unitWidth = Math.max(12, Math.min(50, 900 / result.totalTime()));
            setPreferredSize(new Dimension(LEFT * 2 + unitWidth * result.totalTime(), 90));
        } else {
            setPreferredSize(new Dimension(600, 90));
        }
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (result == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();

        int lastTickX = -100;
        for (int i = 0; i < result.gantt.size(); i++) {
            GanttBlock b = result.gantt.get(i);
            int x = LEFT + b.start * unitWidth;
            int w = (b.end - b.start) * unitWidth;

            g2.setColor(b.isIdle() ? new Color(0xDDDDDD) : COLORS[(b.pid - 1) % COLORS.length]);
            g2.fillRect(x, TOP, w, BAR_HEIGHT);
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x, TOP, w, BAR_HEIGHT);

            // Label in the middle of the bar, only if it fits.
            String label = b.label();
            if (fm.stringWidth(label) < w - 2) {
                g2.setColor(Color.BLACK);
                g2.drawString(label, x + (w - fm.stringWidth(label)) / 2, TOP + BAR_HEIGHT / 2 + 5);
            }

            // Time label under the start of each bar (skip if it would overlap the previous one).
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            if (x - lastTickX >= 18) {
                g2.drawString(String.valueOf(b.start), x - 3, TOP + BAR_HEIGHT + 16);
                lastTickX = x;
            }
            // End time of the last bar.
            if (i == result.gantt.size() - 1) {
                g2.drawString(String.valueOf(b.end), x + w - 3, TOP + BAR_HEIGHT + 16);
            }
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        }
    }
}
