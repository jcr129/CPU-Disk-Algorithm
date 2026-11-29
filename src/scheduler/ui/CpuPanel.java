package scheduler.ui;

import scheduler.cpu.CpuResult;
import scheduler.cpu.CpuScheduler;
import scheduler.cpu.ProcessInfo;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

/**
 * Screen used by every CPU scheduling module (input + output).
 * It only collects input and shows output; the scheduling itself is done by the CpuScheduler.
 */
public class CpuPanel extends JPanel {
    public static final int MAX_PROCESSES = 20;
    public static final int MAX_TIME = 999;

    private final CpuScheduler scheduler;
    private final String[] sample; // arrival, burst, priority

    private final JTextField countField = new JTextField(5);
    private final JTextField arrivalField = new JTextField(35);
    private final JTextField burstField = new JTextField(35);
    private final JTextField priorityField = new JTextField(35);

    private final GanttChartPanel gantt = new GanttChartPanel();
    private final DefaultTableModel tableModel;
    private final JLabel summary = new JLabel(" ");

    public CpuPanel(CpuScheduler scheduler, String[] sample, Runnable onBack) {
        this.scheduler = scheduler;
        this.sample = sample;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ---------- Title ----------
        JLabel title = new JLabel(scheduler.getName());
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        // ---------- Input form ----------
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Input (separate values with spaces, e.g. 0 2 4 5)"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        int row = 0;
        addRow(form, c, row++, "Number of processes (1-" + MAX_PROCESSES + "):", countField);
        addRow(form, c, row++, "Arrival times (P1 P2 ...):", arrivalField);
        addRow(form, c, row++, "Burst times (P1 P2 ...):", burstField);
        if (scheduler.usesPriority()) {
            addRow(form, c, row++, "Priorities (lower number = higher priority):", priorityField);
        }

        JButton simulate = new JButton("Simulate");
        JButton load = new JButton("Load Sample Data");
        JButton reset = new JButton("Reset / Clear");
        JButton back = new JButton("Back to Main Menu");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(simulate);
        buttons.add(load);
        buttons.add(reset);
        buttons.add(back);

        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.NORTH);
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        // ---------- Output ----------
        String[] columns = scheduler.usesPriority()
                ? new String[]{"PID", "Arrival", "Burst", "Priority", "Completion", "Turnaround", "Waiting", "Response"}
                : new String[]{"PID", "Arrival", "Burst", "Completion", "Turnaround", "Waiting", "Response"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int col) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(22);

        JScrollPane ganttScroll = new JScrollPane(gantt);
        ganttScroll.setBorder(BorderFactory.createTitledBorder("Gantt Chart"));
        ganttScroll.setPreferredSize(new Dimension(800, 115));

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Results per Process"));

        summary.setFont(new Font("Monospaced", Font.BOLD, 14));
        summary.setBorder(BorderFactory.createTitledBorder("Averages and Performance"));

        JPanel output = new JPanel(new BorderLayout(5, 5));
        output.add(ganttScroll, BorderLayout.NORTH);
        output.add(tableScroll, BorderLayout.CENTER);
        output.add(summary, BorderLayout.SOUTH);
        add(output, BorderLayout.CENTER);

        // ---------- Button actions ----------
        simulate.addActionListener(e -> runSimulation());
        load.addActionListener(e -> loadSample());
        reset.addActionListener(e -> reset());
        back.addActionListener(e -> onBack.run());
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, JTextField field) {
        c.gridx = 0;
        c.gridy = row;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
    }

    private void loadSample() {
        arrivalField.setText(sample[0]);
        burstField.setText(sample[1]);
        priorityField.setText(sample[2]);
        countField.setText(String.valueOf(sample[0].trim().split("\\s+").length));
    }

    private void reset() {
        countField.setText("");
        arrivalField.setText("");
        burstField.setText("");
        priorityField.setText("");
        tableModel.setRowCount(0);
        gantt.setResult(null);
        summary.setText(" ");
    }

    /** Reads and checks the input, runs the algorithm, and shows the output. */
    private void runSimulation() {
        List<ProcessInfo> processes;
        try {
            processes = readInput();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CpuResult r = scheduler.schedule(processes);
        gantt.setResult(r);

        tableModel.setRowCount(0);
        for (int i = 0; i < processes.size(); i++) {
            ProcessInfo p = processes.get(i);
            if (scheduler.usesPriority()) {
                tableModel.addRow(new Object[]{p.name(), p.arrival, p.burst, p.priority,
                        r.completion[i], r.turnaround(i), r.waiting(i), r.response(i)});
            } else {
                tableModel.addRow(new Object[]{p.name(), p.arrival, p.burst,
                        r.completion[i], r.turnaround(i), r.waiting(i), r.response(i)});
            }
        }

        summary.setText(String.format(
                "<html>Average Turnaround Time: %.2f &nbsp;&nbsp; Average Waiting Time: %.2f &nbsp;&nbsp; Average Response Time: %.2f<br>"
                        + "CPU Utilization: %.2f%% (%d busy / %d total) &nbsp;&nbsp; Throughput: %.4f processes per time unit</html>",
                r.avgTurnaround(), r.avgWaiting(), r.avgResponse(),
                r.utilization(), r.busyTime(), r.totalTime(), r.throughput()));
    }

    private List<ProcessInfo> readInput() {
        int n = InputParser.parseInt(countField.getText(), "Number of processes", 1, MAX_PROCESSES);
        int[] arrival = InputParser.parseList(arrivalField.getText(), "Arrival times", 0, MAX_TIME);
        int[] burst = InputParser.parseList(burstField.getText(), "Burst times", 1, MAX_TIME);
        checkCount(arrival, n, "arrival times");
        checkCount(burst, n, "burst times");

        int[] priority = new int[n];
        if (scheduler.usesPriority()) {
            priority = InputParser.parseList(priorityField.getText(), "Priorities", 0, 99);
            checkCount(priority, n, "priorities");
        }

        List<ProcessInfo> list = new ArrayList<ProcessInfo>();
        for (int i = 0; i < n; i++) {
            list.add(new ProcessInfo(i + 1, arrival[i], burst[i], priority[i]));
        }
        return list;
    }

    private void checkCount(int[] values, int n, String what) {
        if (values.length != n) {
            throw new IllegalArgumentException("Number of processes is " + n + " but you entered "
                    + values.length + " " + what + ". Enter exactly " + n + ".");
        }
    }
}
