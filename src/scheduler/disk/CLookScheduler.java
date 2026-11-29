package scheduler.disk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Circular LOOK (C-LOOK) Disk Scheduling
 * Owner: Ferrer, Johann Sebastian
 *
 * How it works (direction = toward higher cylinders):
 *   1. Serve all requests at or above the head, going up in order.
 *   2. At the LAST request (not the disk end), jump to the LOWEST pending request.
 *   3. Continue going up and serve the remaining requests.
 * Direction = toward lower cylinders is the mirror image.
 *
 * Conventions (Section 4.3):
 *   - The return jump IS counted in total head movement and shown in the path.
 *   - Duplicate requests are served consecutively (zero movement), because sorting
 *     puts equal numbers next to each other.
 */
public class CLookScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "Circular LOOK (C-LOOK)";
    }

    @Override
    public boolean usesDirection() {
        return true;
    }

    @Override
    public DiskResult schedule(int[] requests, int head, int diskSize, boolean towardHigher) {
        DiskResult result = new DiskResult(head, requests.length);

        int[] sorted = requests.clone();
        Arrays.sort(sorted); // ascending

        List<Integer> firstSweep = new ArrayList<Integer>();  // served before the jump
        List<Integer> secondSweep = new ArrayList<Integer>(); // served after the jump

        if (towardHigher) {
            // Going up: requests >= head (ascending), then jump to the lowest and go up again.
            for (int c : sorted) if (c >= head) firstSweep.add(c);
            for (int c : sorted) if (c < head) secondSweep.add(c);
        } else {
            // Going down: requests <= head (descending), then jump to the highest and go down again.
            for (int i = sorted.length - 1; i >= 0; i--) if (sorted[i] <= head) firstSweep.add(sorted[i]);
            for (int i = sorted.length - 1; i >= 0; i--) if (sorted[i] > head) secondSweep.add(sorted[i]);
        }

        for (int c : firstSweep) result.moveTo(c);

        if (!secondSweep.isEmpty()) {
            // The first move of the second sweep is the circular jump.
            // Remember where it ends so the graph can draw it as a dashed line.
            result.jumpEndIndex = (firstSweep.isEmpty()) ? -1 : result.path.size();
            for (int c : secondSweep) result.moveTo(c);
        }
        return result;
    }
}
