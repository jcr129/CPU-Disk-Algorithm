package scheduler.cpu;

/**
 * One bar of the Gantt chart: a process (or idle time) from start to end.
 * pid = -1 means the CPU is idle.
 */
public class GanttBlock {
    public static final int IDLE = -1;

    public final int pid;
    public final int start;
    public final int end;

    public GanttBlock(int pid, int start, int end) {
        this.pid = pid;
        this.start = start;
        this.end = end;
    }

    public boolean isIdle() {
        return pid == IDLE;
    }

    public String label() {
        return isIdle() ? "Idle" : "P" + pid;
    }
}
