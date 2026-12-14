import java.io.*;
import java.nio.file.*;
import java.util.Arrays;

public class FrequencyCounter {

    static int bufferSize(int n, long fileSize) {
        long groups = Math.max(1, (1 << 20) / n);
        groups = Math.min(groups, Math.max(1, fileSize / n));
        return (int) Math.min(groups * n, Integer.MAX_VALUE - 8);
    }

    public static final class Result {
        public final SymbolTable table;
        public final byte[] tail;
        Result(SymbolTable table, byte[] tail) { this.table = table; this.tail = tail; }
    }

    public static Result count(Path input, int n) throws IOException {
        long fileSize = Files.size(input);
        SymbolTable table = new SymbolTable(n);
        if (n > fileSize) {
            return new Result(table, Files.readAllBytes(input));
        }
        byte[] buf = new byte[bufferSize(n, fileSize)];
        byte[] tail = new byte[0];
        try (InputStream in = Files.newInputStream(input)) {
            int got;
            while ((got = in.readNBytes(buf, 0, buf.length)) > 0) {
                int full = got - got % n;
                for (int off = 0; off < full; off += n) table.add(buf, off);
                if (full < got) tail = Arrays.copyOfRange(buf, full, got);
            }
        }
        return new Result(table, tail);
    }
}
