package scheduler.disk;

import java.util.ArrayList;
import java.util.List;

public class DiskResult {
    public final List<Integer> path = new ArrayList<Integer>();
    public final int requestCount;
    public int jumpEndIndex = -1;

    public DiskResult(int initialHead, int requestCount) {
        path.add(initialHead);
        this.requestCount = requestCount;
    }

    public void moveTo(int cylinder) {
        path.add(cylinder);
    }

    public int stepMovement(int i) {
        return Math.abs(path.get(i) - path.get(i - 1));
    }

    public int totalMovement() {
        int total = 0;
        for (int i = 1; i < path.size(); i++) total += stepMovement(i);
        return total;
    }

    public double averageSeek() {
        return requestCount == 0 ? 0 : (double) totalMovement() / requestCount;
    }
}
