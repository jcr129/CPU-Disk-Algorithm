package scheduler.cpu;

import java.util.List;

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
        int running = -1;

        while (finished < n) {
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (remaining[i] > 0 && processes.get(i).arrival <= time) {
                    if (best == -1 || isBetter(processes.get(i), processes.get(best))) {
                        best = i;
                    }
                }
            }

            if (best == -1) {
                result.addSlice(GanttBlock.IDLE, time, time + 1);
                time++;
                continue;
            }

            if (running != -1 && remaining[running] > 0
                    && processes.get(best).priority >= processes.get(running).priority) {
                best = running;
            }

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

    private boolean isBetter(ProcessInfo a, ProcessInfo b) {
        if (a.priority != b.priority) return a.priority < b.priority;
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid < b.pid;
    }
}
