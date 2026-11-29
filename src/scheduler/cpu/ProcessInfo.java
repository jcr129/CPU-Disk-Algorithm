package scheduler.cpu;

public class ProcessInfo {
    public final int pid;
    public final int arrival;
    public final int burst;
    public final int priority;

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
