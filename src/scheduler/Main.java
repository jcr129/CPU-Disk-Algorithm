package scheduler;

import scheduler.cpu.PriorityPreemptiveScheduler;
import scheduler.cpu.SjfScheduler;
import scheduler.disk.CLookScheduler;
import scheduler.disk.FcfsDiskScheduler;
import scheduler.ui.AboutPanel;
import scheduler.ui.CpuPanel;
import scheduler.ui.DiskPanel;
import scheduler.ui.SampleData;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

/**
 * Main window and main menu. Integrates the four modules (Leader's part).
 * Each screen is a "card"; the menu buttons switch between cards.
 */
public class Main {
    private final JFrame frame = new JFrame("CPU and Disk Scheduling Simulator - ICS26012");
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);

    public Main() {
        Runnable backToMenu = () -> cards.show(root, "menu");

        root.add(buildMenu(), "menu");
        root.add(new CpuPanel(new SjfScheduler(),
                new String[]{SampleData.SJF_ARRIVAL, SampleData.SJF_BURST, ""}, backToMenu), "sjf");
        root.add(new CpuPanel(new PriorityPreemptiveScheduler(),
                new String[]{SampleData.PRIO_ARRIVAL, SampleData.PRIO_BURST, SampleData.PRIO_PRIORITY}, backToMenu), "prio");
        root.add(new DiskPanel(new FcfsDiskScheduler(), backToMenu), "fcfs");
        root.add(new DiskPanel(new CLookScheduler(), backToMenu), "clook");
        root.add(new AboutPanel(backToMenu), "about");

        frame.setContentPane(root);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1050, 760);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel buildMenu() {
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createEmptyBorder(40, 250, 40, 250));

        JLabel title = new JLabel("CPU and Disk Scheduling Simulator");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.add(title);
        menu.add(spacer(25));

        menu.add(group("CPU Scheduling",
                button("Shortest Job First (SJF) - Non-preemptive", "sjf"),
                button("Priority Scheduling - Preemptive", "prio")));
        menu.add(spacer(15));
        menu.add(group("Disk Scheduling",
                button("First-Come, First-Served (FCFS)", "fcfs"),
                button("Circular LOOK (C-LOOK)", "clook")));
        menu.add(spacer(15));

        JButton exit = new JButton("Exit");
        exit.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(frame, "Exit the program?", "Exit", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) System.exit(0);
        });
        menu.add(group("Other", button("About", "about"), exit));
        return menu;
    }

    private JButton button(String text, String card) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 16));
        b.addActionListener(e -> cards.show(root, card));
        return b;
    }

    private JPanel group(String name, JButton first, JButton second) {
        JPanel p = new JPanel(new GridLayout(2, 1, 8, 8));
        p.setBorder(BorderFactory.createTitledBorder(name));
        first.setFont(new Font("SansSerif", Font.PLAIN, 16));
        second.setFont(new Font("SansSerif", Font.PLAIN, 16));
        p.add(first);
        p.add(second);
        p.setMaximumSize(new Dimension(600, 120));
        return p;
    }

    private Component spacer(int h) {
        JPanel s = new JPanel();
        s.setMaximumSize(new Dimension(1, h));
        s.setPreferredSize(new Dimension(1, h));
        return s;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::new);
    }
}
