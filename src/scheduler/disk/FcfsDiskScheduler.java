package scheduler.disk;

/**
 * First-Come, First-Served (FCFS) Disk Scheduling
 * Owner: Reyes, Joaquin Carlos
 *
 * How it works:
 *   Requests are served exactly in the order they arrived in the queue.
 *   The head moves from its current position straight to the next request.
 *   Direction and disk size do not affect the order.
 *   Duplicate requests are served one after another (zero movement).
 */
public class FcfsDiskScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "First-Come, First-Served (FCFS) - Disk";
    }

    @Override
    public boolean usesDirection() {
        return false;
    }

    @Override
    public DiskResult schedule(int[] requests, int head, int diskSize, boolean towardHigher) {
        DiskResult result = new DiskResult(head, requests.length);
        for (int cylinder : requests) {
            result.moveTo(cylinder);
        }
        return result;
    }
}
