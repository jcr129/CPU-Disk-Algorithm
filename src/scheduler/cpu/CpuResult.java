package scheduler.cpu;

import java.util.ArrayList;
import java.util.List;

/**
 * Output of a CPU scheduling algorithm.
 * The algorithm only fills in the Gantt chart, completion times and first-run times.
 * All metrics are computed here with the formulas from Section 4.3, so every CPU
 * module computes them the same way.
 */
public class CpuResult {
    public final List<ProcessInfo> processes;
    public final List<GanttBlock> gantt = new ArrayList<GanttBlock>();
    public final int[] completion;  // index = position in processes list
    public final int[] firstRun;    // first time the process got the CPU

    public CpuResult(List<ProcessInfo> processes) {
        this.processes = processes;
        this.completion = new int[processes.size()];
        this.firstRun = new int[processes.size()];
    }

    /**
     * Adds one time slice to the Gantt chart. If it continues the previous
     * block (same process, no gap), the two are merged into one bar.
     */
    public void addSlice(int pid, int start, int end) {
        if (!gantt.isEmpty()) {
            GanttBlock last = gantt.get(gantt.size() - 1);
            if (last.pid == pid && last.end == start) {
                gantt.set(gantt.size() - 1, new GanttBlock(pid, last.start, end));
                return;
            }
        }
        gantt.add(new GanttBlock(pid, start, end));
    }

    // ---- Formulas (Section 4.3) ----

    /** Turnaround = Completion - Arrival */
    public int turnaround(int i) {
        return completion[i] - processes.get(i).arrival;
    }

    /** Waiting = Turnaround - Burst */
    public int waiting(int i) {
        return turnaround(i) - processes.get(i).burst;
    }

    /** Response = First CPU time - Arrival */
    public int response(int i) {
        return firstRun[i] - processes.get(i).arrival;
    }

    public double avgTurnaround() {
        double sum = 0;
        for (int i = 0; i < processes.size(); i++) sum += turnaround(i);
        return sum / processes.size();
    }

    public double avgWaiting() {
        double sum = 0;
        for (int i = 0; i < processes.size(); i++) sum += waiting(i);
        return sum / processes.size();
    }

    public double avgResponse() {
        double sum = 0;
        for (int i = 0; i < processes.size(); i++) sum += response(i);
        return sum / processes.size();
    }

    /** Total time = from time 0 until the last process finishes. */
    public int totalTime() {
        return gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).end;
    }

    /** Busy time = total time minus idle time. */
    public int busyTime() {
        int busy = 0;
        for (GanttBlock b : gantt) {
            if (!b.isIdle()) busy += b.end - b.start;
        }
        return busy;
    }

    /** Utilization = busy time / total time x 100 */
    public double utilization() {
        return totalTime() == 0 ? 0 : busyTime() * 100.0 / totalTime();
    }

    /** Throughput = processes / total time */
    public double throughput() {
        return totalTime() == 0 ? 0 : (double) processes.size() / totalTime();
    }
}
