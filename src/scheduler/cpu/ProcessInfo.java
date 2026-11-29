package scheduler.cpu;

/**
 * One process given by the user (input only).
 * Shared by all CPU scheduling modules.
 */
public class ProcessInfo {
    public final int pid;       // 1, 2, 3 ... shown as P1, P2, P3
    public final int arrival;
    public final int burst;
    public final int priority;  // lower number = higher priority (ignored by SJF)

    public ProcessInfo(int pid, int arrival, int burst, int priority) {
        this.pid = pid;
        this.arrival = arrival;
        this.burst = burst;
        this.priority = priority;
    }

    public String name() {
        return "P" + pid;
    }
}
