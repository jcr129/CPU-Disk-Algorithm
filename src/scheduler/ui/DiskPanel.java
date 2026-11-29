package scheduler.ui;

import scheduler.disk.DiskResult;
import scheduler.disk.DiskScheduler;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Screen used by every disk scheduling module (input + output).
 * It only collects input and shows output; the scheduling itself is done by the DiskScheduler.
 */
public class DiskPanel extends JPanel {
    public static final int MAX_REQUESTS = 50;
    public static final int MAX_DISK_SIZE = 10000;

    private final DiskScheduler scheduler;

    private final JTextField requestField = new JTextField(40);
    private final JTextField headField = new JTextField(6);
    private final JTextField sizeField = new JTextField(6);
    private final JComboBox<String> directionBox =
            new JComboBox<String>(new String[]{"Toward higher cylinders (up)", "Toward lower cylinders (down)"});

    private final DefaultTableModel tableModel;
    private final HeadPathPanel graph = new HeadPathPanel();
    private final JLabel summary = new JLabel(" ");

    public DiskPanel(DiskScheduler scheduler, Runnable onBack) {
        this.scheduler = scheduler;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel(scheduler.getName());
        title.setFont(new Font("SansSerif", Font.BOLD, 20));

        // ---------- Input form ----------
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Input (separate requests with spaces, e.g. 98 183 37)"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        sizeField.setText("200");
        int row = 0;
        addRow(form, c, row++, "Request queue (1-" + MAX_REQUESTS + " cylinders):", requestField);
        addRow(form, c, row++, "Initial head position:", headField);
        addRow(form, c, row++, "Disk size N (cylinders 0 to N-1):", sizeField);
        if (scheduler.usesDirection()) {
            c.gridx = 0;
            c.gridy = row;
            form.add(new JLabel("Initial direction:"), c);
            c.gridx = 1;
            form.add(directionBox, c);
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
        tableModel = new DefaultTableModel(new String[]{"Step", "From", "To", "Head Movement"}, 0) {
            @Override
            public boolean isCellEditable(int r, int col) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(22);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createTitledBorder("Order of Service"));

        JScrollPane graphScroll = new JScrollPane(graph);
        graphScroll.setBorder(BorderFactory.createTitledBorder(scheduler.usesDirection()
                ? "Head Path (dashed red line = return jump)" : "Head Path"));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, graphScroll);
        split.setDividerLocation(360);

        summary.setFont(new Font("Monospaced", Font.BOLD, 14));
        summary.setBorder(BorderFactory.createTitledBorder("Results"));

        JPanel output = new JPanel(new BorderLayout(5, 5));
        output.add(split, BorderLayout.CENTER);
        output.add(summary, BorderLayout.SOUTH);
        add(output, BorderLayout.CENTER);

        simulate.addActionListener(e -> runSimulation());
        load.addActionListener(e -> {
            requestField.setText(SampleData.DISK_REQUESTS);
            headField.setText(SampleData.DISK_HEAD);
            sizeField.setText(SampleData.DISK_SIZE);
            directionBox.setSelectedIndex(0);
        });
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

    private void reset() {
        requestField.setText("");
        headField.setText("");
        sizeField.setText("200");
        directionBox.setSelectedIndex(0);
        tableModel.setRowCount(0);
        graph.setResult(null, 200);
        summary.setText(" ");
    }

    /** Reads and checks the input, runs the algorithm, and shows the output. */
    private void runSimulation() {
        int size, head;
        int[] requests;
        try {
            size = InputParser.parseInt(sizeField.getText(), "Disk size", 2, MAX_DISK_SIZE);
            head = InputParser.parseInt(headField.getText(), "Initial head position", 0, size - 1);
            requests = InputParser.parseList(requestField.getText(), "Request queue", 0, size - 1);
            if (requests.length > MAX_REQUESTS) {
                throw new IllegalArgumentException("Too many requests (" + requests.length
                        + "). The maximum is " + MAX_REQUESTS + ".");
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Input", JOptionPane.WARNING_MESSAGE);
            return;
        }
        boolean up = directionBox.getSelectedIndex() == 0;

        DiskResult r = scheduler.schedule(requests, head, size, up);

        tableModel.setRowCount(0);
        StringBuilder sequence = new StringBuilder();
        sequence.append(r.path.get(0));
        for (int i = 1; i < r.path.size(); i++) {
            String note = (i == r.jumpEndIndex) ? " (jump)" : "";
            tableModel.addRow(new Object[]{i, r.path.get(i - 1), r.path.get(i), r.stepMovement(i) + note});
            sequence.append(" -> ").append(r.path.get(i));
        }
        graph.setResult(r, size);

        summary.setText(String.format(
                "<html>Seek sequence: %s<br>Total head movement: %d cylinders &nbsp;&nbsp; "
                        + "Average seek distance: %.2f cylinders per request (%d requests)</html>",
                sequence, r.totalMovement(), r.averageSeek(), r.requestCount));
    }
}
