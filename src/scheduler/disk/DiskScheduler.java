package scheduler.disk;

/**
 * Shared interface for every disk scheduling module.
 */
public interface DiskScheduler {
    /** Name shown on the menu and screen title. */
    String getName();

    /** True if the algorithm needs an initial direction (SCAN family). */
    boolean usesDirection();

    /**
     * Runs the algorithm.
     * @param requests  cylinder numbers in the order they arrived
     * @param head      initial head position
     * @param diskSize  number of cylinders N (cylinders 0 to N-1)
     * @param towardHigher true = head moves toward higher cylinder numbers first
     */
    DiskResult schedule(int[] requests, int head, int diskSize, boolean towardHigher);
}
