package scheduler.disk;

public interface DiskScheduler {
    String getName();

    boolean usesDirection();

    /**
     * Runs the algorithm.
     * @param requests
     * @param head
     * @param diskSize
     * @param towardHigher
     */
    DiskResult schedule(int[] requests, int head, int diskSize, boolean towardHigher);
}
