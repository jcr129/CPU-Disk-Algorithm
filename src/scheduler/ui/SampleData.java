package scheduler.ui;

public class SampleData {

    // ---- SJF (non-preemptive) ----
    public static final String SJF_ARRIVAL = "0 2 4 5 20";
    public static final String SJF_BURST   = "7 4 1 4 3";

    // ---- Priority (preemptive) ----
    public static final String PRIO_ARRIVAL  = "0 1 2 3 4";
    public static final String PRIO_BURST    = "5 3 8 6 2";
    public static final String PRIO_PRIORITY = "3 1 4 2 4";

    // ---- Disk (both FCFS and C-LOOK) ----
    public static final String DISK_REQUESTS = "98 183 37 122 14 124 65 67";
    public static final String DISK_HEAD = "53";
    public static final String DISK_SIZE = "200";
}
