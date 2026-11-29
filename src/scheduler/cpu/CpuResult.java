package scheduler.cpu;

import java.util.ArrayList;
import java.util.List;

public class CpuResult {
    public final List<ProcessInfo> processes;
    public final List<GanttBlock> gantt = new ArrayList<GanttBlock>();
    public final int[] completion;
    public final int[] firstRun;

    public CpuResult(List<ProcessInfo> processes) {
        this.processes = processes;
        this.completion = new int[processes.size()];
        this.firstRun = new int[processes.size()];
    }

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

    public int turnaround(int i) {
        return completion[i] - processes.get(i).arrival;
    }

    public int waiting(int i) {
        return turnaround(i) - processes.get(i).burst;
    }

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

    public int totalTime() {
        return gantt.isEmpty() ? 0 : gantt.get(gantt.size() - 1).end;
    }

    public int busyTime() {
        int busy = 0;
        for (GanttBlock b : gantt) {
            if (!b.isIdle()) busy += b.end - b.start;
        }
        return busy;
    }

    public double utilization() {
        return totalTime() == 0 ? 0 : busyTime() * 100.0 / totalTime();
    }

    public double throughput() {
        return totalTime() == 0 ? 0 : (double) processes.size() / totalTime();
    }
}
