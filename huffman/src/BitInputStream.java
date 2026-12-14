import java.io.*;

public class BitInputStream implements Closeable {
    private final InputStream in;
    private long acc;
    private int nbits;

    public BitInputStream(InputStream in) { this.in = in; }

    public int readBit() throws IOException {
        if (nbits == 0) {
            int b = in.read();
            if (b < 0) throw new EOFException("Compressed data ended early");
            acc = b;
            nbits = 8;
        }
        nbits--;
        return (int) (acc >>> nbits) & 1;
    }

    public long readBits(int count) throws IOException {
        while (nbits < count) {
            int b = in.read();
            if (b < 0) throw new EOFException("Compressed data ended early");
            acc = (acc << 8) | b;
            nbits += 8;
        }
        nbits -= count;
        return (acc >>> nbits) & ((1L << count) - 1);
    }

    public int readInt() throws IOException { return (int) readBits(32); }

    public long readLong() throws IOException {
        long hi = readInt() & 0xFFFFFFFFL;
        long lo = readInt() & 0xFFFFFFFFL;
        return (hi << 32) | lo;
    }

    public void readBytes(byte[] b, int off, int len) throws IOException {
        if (nbits == 0) {
            int got = in.readNBytes(b, off, len);
            if (got < len) throw new EOFException("Compressed data ended early");
            return;
        }
        for (int i = 0; i < len; i++) b[off + i] = (byte) readBits(8);
    }

    @Override public void close() throws IOException { in.close(); }
}
