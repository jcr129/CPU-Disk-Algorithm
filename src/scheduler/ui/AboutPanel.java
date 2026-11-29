package scheduler.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/** About screen: group number and members. Edit GROUP_NO and SECTION below. */
public class AboutPanel extends JPanel {
    public static final String GROUP_NO = "2";
    public static final String SECTION = "3ITH";

    public AboutPanel(Runnable onBack) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel text = new JLabel("<html><div style='text-align:center'>"
                + "<h1>CPU and Disk Scheduling Simulator</h1>"
                + "<h3>ICS26012 - Operating Systems</h3>"
                + "<p>Section " + SECTION + " &nbsp;|&nbsp; Group " + GROUP_NO + "</p><br>"
                + "<table cellpadding='6'>"
                + "<tr><th align='left'>Member</th><th align='left'>Algorithm</th></tr>"
                + "<tr><td>Anciro, Gwyneth Amber</td><td>Priority Scheduling (Preemptive) - CPU</td></tr>"
                + "<tr><td>Sunga, Riley D.</td><td>Shortest Job First (Non-preemptive) - CPU</td></tr>"
                + "<tr><td>Reyes, Joaquin Carlos</td><td>First-Come, First-Served - Disk</td></tr>"
                + "<tr><td>Ferrer, Johann Sebastian</td><td>C-LOOK - Disk</td></tr>"
                + "</table></div></html>", SwingConstants.CENTER);
        text.setFont(new Font("SansSerif", Font.PLAIN, 15));
        add(text, BorderLayout.CENTER);

        JButton back = new JButton("Back to Main Menu");
        back.addActionListener(e -> onBack.run());
        JPanel bottom = new JPanel(new FlowLayout());
        bottom.add(back);
        add(bottom, BorderLayout.SOUTH);
    }
}
