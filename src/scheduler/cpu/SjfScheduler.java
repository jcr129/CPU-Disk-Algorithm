package scheduler.cpu;

import java.util.List;

/**
 * Shortest Job First (SJF) - Non-preemptive
 * Owner: Sunga, Riley D.
 *
 * How it works:
 *   Whenever the CPU is free, pick the arrived process with the smallest burst time
 *   and run it until it finishes (no interruption).
 *
 * Tie rule (Section 4.3): equal burst -> earlier arrival first -> lower PID first.
 * If no process has arrived yet, the CPU stays idle until the next arrival.
 */
public class SjfScheduler implements CpuScheduler {

    @Override
    public String getName() {
        return "Shortest Job First (SJF) - Non-preemptive";
    }

    @Override
    public boolean usesPriority() {
        return false;
    }

    @Override
    public CpuResult schedule(List<ProcessInfo> processes) {
        CpuResult result = new CpuResult(processes);
        int n = processes.size();
        boolean[] done = new boolean[n];
        int finished = 0;
        int time = 0;

        while (finished < n) {
            // 1. Find the best process among those that have arrived and are not done.
            int pick = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && processes.get(i).arrival <= time) {
                    if (pick == -1 || isBetter(processes.get(i), processes.get(pick))) {
                        pick = i;
                    }
                }
            }

            // 2. Nobody is ready: CPU is idle until the next process arrives.
            if (pick == -1) {
                int nextArrival = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i]) nextArrival = Math.min(nextArrival, processes.get(i).arrival);
                }
                result.addSlice(GanttBlock.IDLE, time, nextArrival);
                time = nextArrival;
                continue;
            }

            // 3. Run the chosen process to completion (non-preemptive).
            ProcessInfo p = processes.get(pick);
            result.firstRun[pick] = time;
            result.addSlice(p.pid, time, time + p.burst);
            time += p.burst;
            result.completion[pick] = time;
            done[pick] = true;
            finished++;
        }
        return result;
    }

    /** True if a should run before b: shorter burst, then earlier arrival, then lower PID. */
    private boolean isBetter(ProcessInfo a, ProcessInfo b) {
        if (a.burst != b.burst) return a.burst < b.burst;
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid < b.pid;
    }
}
