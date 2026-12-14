import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ActivitySelection {

    static final String ID = "23010270";

    static class Activity {
        final long start, finish, weight;
        Activity(long s, long f, long w) { start = s; finish = f; weight = w; }
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Usage: java -jar activity_" + ID + ".jar <absolute_path_to_input_file>");
            System.exit(1);
        }
        Path input = Paths.get(args[0]).toAbsolutePath();
        Activity[] acts = readInput(input);

        long best = maxWeight(acts);

        Path output = outputPath(input);
        Files.writeString(output, best + System.lineSeparator());
        System.out.println("Max weight = " + best + " -> " + output);
    }

    static Activity[] readInput(Path p) throws IOException {
        try (InputStream in = new BufferedInputStream(Files.newInputStream(p), 1 << 16)) {
            int n = (int) nextLong(in);
            Activity[] acts = new Activity[n];
            for (int i = 0; i < n; i++) {
                long s = nextLong(in);
                long f = nextLong(in);
                long w = nextLong(in);
                acts[i] = new Activity(s, f, w);
            }
            return acts;
        }
    }

    static long nextLong(InputStream in) throws IOException {
        int c = in.read();
        while (c != -1 && c != '-' && (c < '0' || c > '9')) c = in.read();
        if (c == -1) throw new EOFException("Input file ended early");
        boolean neg = (c == '-');
        if (neg) c = in.read();
        long v = 0;
        while (c >= '0' && c <= '9') {
            v = v * 10 + (c - '0');
            c = in.read();
        }
        return neg ? -v : v;
    }

    static Path outputPath(Path input) {
        String name = input.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String base = (dot > 0) ? name.substring(0, dot) : name;
        return input.resolveSibling(base + "_" + ID + ".out");
    }

    static long maxWeight(Activity[] acts) {
        int n = acts.length;
        Activity[] a = acts.clone();
        Arrays.sort(a, Comparator.<Activity>comparingLong(x -> x.finish).thenComparingLong(x -> x.start));

        long[] finish = new long[n];
        for (int i = 0; i < n; i++) finish[i] = a[i].finish;

        long[] dp = new long[n + 1];
        for (int i = 1; i <= n; i++) {
            Activity cur = a[i - 1];
            int p = countFinishedBy(finish, i - 1, cur.start);
            dp[i] = Math.max(dp[i - 1], cur.weight + dp[p]);
        }
        return dp[n];
    }

    static int countFinishedBy(long[] finish, int hi, long t) {
        int lo = 0;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (finish[mid] <= t) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
}
