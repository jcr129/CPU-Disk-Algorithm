package scheduler.cpu;

// Owner: Riley D. Sunga

import java.util.List;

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
            int pick = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && processes.get(i).arrival <= time) {
                    if (pick == -1 || isBetter(processes.get(i), processes.get(pick))) {
                        pick = i;
                    }
                }
            }

            if (pick == -1) {
                int nextArrival = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!done[i]) nextArrival = Math.min(nextArrival, processes.get(i).arrival);
                }
                result.addSlice(GanttBlock.IDLE, time, nextArrival);
                time = nextArrival;
                continue;
            }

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

    private boolean isBetter(ProcessInfo a, ProcessInfo b) {
        if (a.burst != b.burst) return a.burst < b.burst;
        if (a.arrival != b.arrival) return a.arrival < b.arrival;
        return a.pid < b.pid;
    }
}
