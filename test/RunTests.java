import scheduler.cpu.CpuResult;
import scheduler.cpu.GanttBlock;
import scheduler.cpu.PriorityPreemptiveScheduler;
import scheduler.cpu.ProcessInfo;
import scheduler.cpu.SjfScheduler;
import scheduler.disk.CLookScheduler;
import scheduler.disk.DiskResult;
import scheduler.disk.FcfsDiskScheduler;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks each algorithm against answers solved by hand (expected vs actual).
 * Run: java -cp out:test-out RunTests
 * Not part of the JAR. Use the printed lines for Appendix C (Test Log).
 */
public class RunTests {
    static int passed = 0, failed = 0;

    public static void main(String[] args) {
        // ---------------- SJF ----------------
        CpuResult sjf = new SjfScheduler().schedule(procs(new int[]{0, 2, 4, 5, 20}, new int[]{7, 4, 1, 4, 3}, null));
        check("SJF sample: Gantt", gantt(sjf), "P1[0-7] P3[7-8] P2[8-12] P4[12-16] Idle[16-20] P5[20-23]");
        check("SJF sample: completion", ints(sjf.completion), "7 12 8 16 23");
        check("SJF sample: avg TAT / WT / RT", f(sjf.avgTurnaround()) + " " + f(sjf.avgWaiting()) + " " + f(sjf.avgResponse()), "7.00 3.20 3.20");
        check("SJF sample: utilization / throughput", f(sjf.utilization()) + " " + f4(sjf.throughput()), "82.61 0.2174");

        CpuResult sjfOne = new SjfScheduler().schedule(procs(new int[]{5}, new int[]{3}, null));
        check("SJF single process, late arrival (idle at start)", gantt(sjfOne), "Idle[0-5] P1[5-8]");

        CpuResult sjfTie = new SjfScheduler().schedule(procs(new int[]{0, 0, 0}, new int[]{4, 4, 2}, null));
        check("SJF simultaneous arrival, burst tie -> lower PID", gantt(sjfTie), "P3[0-2] P1[2-6] P2[6-10]");

        // ---------------- Priority (preemptive) ----------------
        CpuResult pr = new PriorityPreemptiveScheduler().schedule(procs(
                new int[]{0, 1, 2, 3, 4}, new int[]{5, 3, 8, 6, 2}, new int[]{3, 1, 4, 2, 4}));
        check("Priority sample: Gantt", gantt(pr), "P1[0-1] P2[1-4] P4[4-10] P1[10-14] P3[14-22] P5[22-24]");
        check("Priority sample: completion", ints(pr.completion), "14 4 22 10 24");
        check("Priority sample: avg TAT / WT / RT", f(pr.avgTurnaround()) + " " + f(pr.avgWaiting()) + " " + f(pr.avgResponse()), "12.80 8.00 6.20");
        check("Priority sample: utilization / throughput", f(pr.utilization()) + " " + f4(pr.throughput()), "100.00 0.2083");

        CpuResult prEqual = new PriorityPreemptiveScheduler().schedule(procs(
                new int[]{0, 1}, new int[]{4, 2}, new int[]{2, 2}));
        check("Priority equal priority does NOT preempt", gantt(prEqual), "P1[0-4] P2[4-6]");

        CpuResult prIdle = new PriorityPreemptiveScheduler().schedule(procs(
                new int[]{0, 6}, new int[]{2, 2}, new int[]{1, 1}));
        check("Priority idle gap", gantt(prIdle), "P1[0-2] Idle[2-6] P2[6-8]");

        // ---------------- FCFS disk ----------------
        int[] req = {98, 183, 37, 122, 14, 124, 65, 67};
        DiskResult fc = new FcfsDiskScheduler().schedule(req, 53, 200, true);
        check("FCFS sample: path", ints(fc.path), "53 98 183 37 122 14 124 65 67");
        check("FCFS sample: total / average", fc.totalMovement() + " " + f(fc.averageSeek()), "640 80.00");

        DiskResult fcDup = new FcfsDiskScheduler().schedule(new int[]{10, 10, 0, 199}, 0, 200, true);
        check("FCFS duplicates + head at boundary", fcDup.totalMovement() + "", "219");

        // ---------------- C-LOOK ----------------
        DiskResult cl = new CLookScheduler().schedule(req, 53, 200, true);
        check("C-LOOK up: path", ints(cl.path), "53 65 67 98 122 124 183 14 37");
        check("C-LOOK up: total / average", cl.totalMovement() + " " + f(cl.averageSeek()), "322 40.25");

        DiskResult clDown = new CLookScheduler().schedule(req, 53, 200, false);
        check("C-LOOK down: path", ints(clDown.path), "53 37 14 183 124 122 98 67 65");
        check("C-LOOK down: total", clDown.totalMovement() + "", "326");

        DiskResult clDup = new CLookScheduler().schedule(new int[]{50, 20, 50, 80}, 50, 200, true);
        check("C-LOOK duplicates + request at head", ints(clDup.path) + " | " + clDup.totalMovement(), "50 50 50 80 20 | 90");

        System.out.println();
        System.out.println("PASSED: " + passed + "   FAILED: " + failed);
        if (failed > 0) System.exit(1);
    }

    // ---------- helpers ----------
    static List<ProcessInfo> procs(int[] at, int[] bt, int[] pr) {
        List<ProcessInfo> list = new ArrayList<ProcessInfo>();
        for (int i = 0; i < at.length; i++) list.add(new ProcessInfo(i + 1, at[i], bt[i], pr == null ? 0 : pr[i]));
        return list;
    }

    static String gantt(CpuResult r) {
        StringBuilder sb = new StringBuilder();
        for (GanttBlock b : r.gantt) sb.append(b.label()).append('[').append(b.start).append('-').append(b.end).append("] ");
        return sb.toString().trim();
    }

    static String ints(int[] a) {
        StringBuilder sb = new StringBuilder();
        for (int x : a) sb.append(x).append(' ');
        return sb.toString().trim();
    }

    static String ints(List<Integer> a) {
        StringBuilder sb = new StringBuilder();
        for (int x : a) sb.append(x).append(' ');
        return sb.toString().trim();
    }

    static String f(double d) { return String.format("%.2f", d); }
    static String f4(double d) { return String.format("%.4f", d); }

    static void check(String name, String actual, String expected) {
        boolean ok = actual.equals(expected);
        if (ok) passed++; else failed++;
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        System.out.println("      expected: " + expected);
        System.out.println("      actual:   " + actual);
    }
}
