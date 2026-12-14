import java.io.*;
import java.nio.file.*;

public class Decompressor {

    public void decompress(Path input, Path output) throws IOException {
        try (BitInputStream in = new BitInputStream(
                     new BufferedInputStream(Files.newInputStream(input), 1 << 16));
             OutputStream out = new BufferedOutputStream(Files.newOutputStream(output), 1 << 16)) {

            if (in.readBits(16) != Compressor.MAGIC) throw new IOException("Not a .hc file");
            int n = in.readInt();
            long originalSize = in.readLong();
            byte[] tail = new byte[in.readInt()];
            in.readBytes(tail, 0, tail.length);
            int k = in.readInt();
            int maxLen = in.readInt();
            int[] count = new int[maxLen + 1];
            for (int l = 1; l <= maxLen; l++) count[l] = in.readInt();
            byte[] symbols = new byte[k * n];
            in.readBytes(symbols, 0, symbols.length);

            long groups = (originalSize - tail.length) / n;
            for (long g = 0; g < groups; g++) {
                long code = 0, first = 0;
                int index = 0;
                for (int l = 1; ; l++) {
                    if (l > maxLen) throw new IOException("Corrupt data: invalid code");
                    code |= in.readBit();
                    if (code - first < count[l]) {
                        out.write(symbols, (index + (int) (code - first)) * n, n);
                        break;
                    }
                    index += count[l];
                    first = (first + count[l]) << 1;
                    code <<= 1;
                }
            }
            out.write(tail);
        }
    }
}
