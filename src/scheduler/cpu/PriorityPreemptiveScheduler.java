package scheduler.cpu;

import java.util.List;

/**
 * Priority Scheduling - Preemptive
 * Owner: Anciro, Gwyneth Amber
 *
 * How it works:
 *   The simulation moves forward one time unit at a time. At each time unit the CPU
 *   runs the ready process with the highest priority (LOWER number = HIGHER priority).
 *   If a new process arrives with a STRICTLY higher priority than the running one,
 *   the running process is preempted (it goes back to waiting with its remaining time).
 *
 * Tie rule (Section 4.3): equal priority -> earlier arrival first -> lower PID first.
 * No aging. If no process is ready, the CPU is idle.
 */
public class PriorityPreemptiveScheduler implements CpuScheduler {

    @Override
    public String getName() {
        return "Priority Scheduling - Preemptive";
    }

    @Override
    public boolean usesPriority() {
        return true;
    }

    @Override
    public CpuResult schedule(List<ProcessInfo> processes) {
        CpuResult result = new CpuResult(processes);
        int n = processes.size();
        int[] remaining = new int[n];
        boolean[] started = new boolean[n];
        for (int i = 0; i < n; i++) remaining[i] = processes.get(i).burst;

        int finished = 0;
        int time = 0;
        int running = -1; // index of the process that ran in the previous time unit

        while (finished < n) {
            // 1. Find the best ready process (arrived and not finished).
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (remaining[i] > 0 && processes.get(i).arrival <= time) {
                    if (best == -1 || isBetter(processes.get(i), processes.get(best))) {
                        best = i;
                    }
                }
            }

            // 2. Nobody is ready: CPU is idle for this time unit.
            if (best == -1) {
                result.addSlice(GanttBlock.IDLE, time, time + 1);
                time++;
                continue;
            }

            // 3. Preemption check: keep the running process unless the best one
            //    has a STRICTLY higher priority (strictly lower number).
            if (running != -1 && remaining[running] > 0
                    && processes.get(best).priority >= processes.get(running).priority) {
                best = running;
            }

            // 4. Run the chosen process for one time unit.
            if (!started[best]) {
                started[best] = true;
                result.firstRun[best] = time;
            }
            result.addSlice(processes.get(best).pid, time, time + 1);
            remaining[best]--;
            time++;

            if (remaining[best] == 0) {
                result.completion[best] = time;
                finished++;
            }
            running = best;
        }
        return result;
    }

    /** True if a should run before b: lower priority number, then earlier arrival, then lower PID. */
    private boolean isBetter(ProcessInfo a, ProcessInfo b) {
        if (a.priority != b.priority) return a.priority < b.priority;
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid < b.pid;
    }
}
