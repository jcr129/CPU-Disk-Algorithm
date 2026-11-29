package scheduler.cpu;

import java.util.List;

/**
 * Shared interface for every CPU scheduling module.
 * The user interface only talks to this interface, so each algorithm
 * can be written and tested on its own.
 */
public interface CpuScheduler {
    /** Name shown on the menu and screen title. */
    String getName();

    /** True if the algorithm needs a priority number for each process. */
    boolean usesPriority();

    /** Runs the algorithm and returns the Gantt chart and times. */
    CpuResult schedule(List<ProcessInfo> processes);
}
