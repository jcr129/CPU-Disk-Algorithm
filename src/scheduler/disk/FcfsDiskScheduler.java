package scheduler.disk;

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
