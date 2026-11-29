package scheduler.cpu;

import java.util.List;

public interface CpuScheduler {
    String getName();

    boolean usesPriority();

    CpuResult schedule(List<ProcessInfo> processes);
}
