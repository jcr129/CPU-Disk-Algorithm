package scheduler.disk;

import java.util.ArrayList;
import java.util.List;

/**
 * Output of a disk scheduling algorithm.
 * path = every head position in order, starting with the initial head position.
 * Head movement is computed here (Section 4.3) so every disk module does it the same way.
 */
public class DiskResult {
    public final List<Integer> path = new ArrayList<Integer>();
    public final int requestCount;
    /** Index in path where a C-SCAN / C-LOOK return jump ends (-1 if none). Used only for drawing. */
    public int jumpEndIndex = -1;

    public DiskResult(int initialHead, int requestCount) {
        path.add(initialHead);
        this.requestCount = requestCount;
    }

    public void moveTo(int cylinder) {
        path.add(cylinder);
    }

    /** Movement of step i (from path[i-1] to path[i]). */
    public int stepMovement(int i) {
        return Math.abs(path.get(i) - path.get(i - 1));
    }

    /** Total head movement = sum of |next - current| over the whole path. */
    public int totalMovement() {
        int total = 0;
        for (int i = 1; i < path.size(); i++) total += stepMovement(i);
        return total;
    }

    /** Average seek distance = total head movement / number of requests. */
    public double averageSeek() {
        return requestCount == 0 ? 0 : (double) totalMovement() / requestCount;
    }
}
