package scheduler.ui;

import scheduler.disk.DiskResult;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;

/**
 * Graph of the head's path.
 * X axis = cylinder number (0 to N-1), Y axis = order of service (goes down step by step).
 * The C-LOOK return jump is drawn as a dashed red line.
 */
public class HeadPathPanel extends JPanel {
    private static final int LEFT = 40, RIGHT = 40, TOP = 40, ROW = 28;

    private DiskResult result;
    private int diskSize = 200;

    public HeadPathPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(500, 200));
    }

    public void setResult(DiskResult result, int diskSize) {
        this.result = result;
        this.diskSize = diskSize;
        int rows = (result == null) ? 5 : result.path.size();
        setPreferredSize(new Dimension(500, TOP + rows * ROW + 20));
        revalidate();
        repaint();
    }

    private int xOf(int cylinder) {
        int width = getWidth() - LEFT - RIGHT;
        return LEFT + (int) Math.round((double) cylinder * width / Math.max(1, diskSize - 1));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (result == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Cylinder axis at the top: ticks at 0, every 1/8 of the disk, and N-1.
        g2.setColor(Color.GRAY);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        int axisY = TOP - 15;
        g2.drawLine(xOf(0), axisY, xOf(diskSize - 1), axisY);
        for (int k = 0; k <= 8; k++) {
            int c = (k == 8) ? diskSize - 1 : k * (diskSize - 1) / 8;
            int x = xOf(c);
            g2.drawLine(x, axisY - 4, x, axisY + 4);
            g2.drawString(String.valueOf(c), x - 8, axisY - 7);
        }

        Stroke solid = new BasicStroke(2f);
        Stroke dashed = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{6f, 5f}, 0f);

        // Lines between successive head positions.
        for (int i = 1; i < result.path.size(); i++) {
            int x1 = xOf(result.path.get(i - 1)), y1 = TOP + (i - 1) * ROW;
            int x2 = xOf(result.path.get(i)), y2 = TOP + i * ROW;
            boolean isJump = (i == result.jumpEndIndex);
            g2.setStroke(isJump ? dashed : solid);
            g2.setColor(isJump ? new Color(0xC0392B) : new Color(0x2E86C1));
            g2.drawLine(x1, y1, x2, y2);
        }

        // Points with their cylinder numbers.
        g2.setStroke(solid);
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        for (int i = 0; i < result.path.size(); i++) {
            int x = xOf(result.path.get(i)), y = TOP + i * ROW;
            g2.setColor(i == 0 ? new Color(0x27AE60) : new Color(0x1B4F72));
            g2.fillOval(x - 5, y - 5, 10, 10);
            g2.setColor(Color.BLACK);
            String label = (i == 0) ? result.path.get(i) + " (start)" : String.valueOf(result.path.get(i));
            g2.drawString(label, x + 8, y + 4);
        }
    }
}
