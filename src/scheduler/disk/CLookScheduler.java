package scheduler.disk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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

        List<Integer> firstSweep = new ArrayList<Integer>();
        List<Integer> secondSweep = new ArrayList<Integer>();

        if (towardHigher) {
            for (int c : sorted) if (c >= head) firstSweep.add(c);
            for (int c : sorted) if (c < head) secondSweep.add(c);
        } else {
            for (int i = sorted.length - 1; i >= 0; i--) if (sorted[i] <= head) firstSweep.add(sorted[i]);
            for (int i = sorted.length - 1; i >= 0; i--) if (sorted[i] > head) secondSweep.add(sorted[i]);
        }

        for (int c : firstSweep) result.moveTo(c);

        if (!secondSweep.isEmpty()) {
            result.jumpEndIndex = (firstSweep.isEmpty()) ? -1 : result.path.size();
            for (int c : secondSweep) result.moveTo(c);
        }
        return result;
    }
}
