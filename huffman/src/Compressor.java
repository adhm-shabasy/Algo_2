import java.io.*;
import java.nio.file.*;

public class Compressor {

    static final int MAGIC = ('H' << 8) | 'C';

    private final int n;

    public Compressor(int n) { this.n = n; }

    public void compress(Path input, Path output) throws IOException {
        FrequencyCounter.Result stats = FrequencyCounter.count(input, n);
        SymbolTable table = stats.table;
        int k = table.size;

        int[] len = HuffmanTree.codeLengths(table.freq, k);
        int maxLen = 0;
        for (int l : len) maxLen = Math.max(maxLen, l);
        int[] order = HuffmanTree.canonicalOrder(len, maxLen);
        long[] code = HuffmanTree.assignCodes(len, order);
        int[] count = HuffmanTree.countPerLength(len, maxLen);

        long originalSize = Files.size(input);
        try (BitOutputStream out = new BitOutputStream(
                new BufferedOutputStream(Files.newOutputStream(output), 1 << 16))) {

            out.writeBits(MAGIC, 16);
            out.writeInt(n);
            out.writeLong(originalSize);
            out.writeInt(stats.tail.length);
            out.writeBytes(stats.tail, 0, stats.tail.length);
            out.writeInt(k);
            out.writeInt(maxLen);
            for (int l = 1; l <= maxLen; l++) out.writeInt(count[l]);
            for (int id : order) out.writeBytes(table.keys, id * n, n);

            if (k > 0) try (InputStream in = Files.newInputStream(input)) {
                byte[] buf = new byte[FrequencyCounter.bufferSize(n, originalSize)];
                int got;
                while ((got = in.readNBytes(buf, 0, buf.length)) > 0) {
                    int full = got - got % n;
                    for (int off = 0; off < full; off += n) {
                        int id = table.find(buf, off);
                        out.writeBits(code[id], len[id]);
                    }
                }
            }
        }
    }
}
