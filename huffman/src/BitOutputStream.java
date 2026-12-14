import java.io.*;

public class BitOutputStream implements Closeable {
    private final OutputStream out;
    private long acc;
    private int nbits;

    public BitOutputStream(OutputStream out) { this.out = out; }

    public void writeBit(int bit) throws IOException {
        writeBits(bit, 1);
    }

    public void writeBits(long value, int count) throws IOException {
        acc = (acc << count) | (value & ((1L << count) - 1));
        nbits += count;
        while (nbits >= 8) {
            nbits -= 8;
            out.write((int) (acc >>> nbits));
        }
    }

    public void writeInt(int v) throws IOException { writeBits(v & 0xFFFFFFFFL, 32); }

    public void writeLong(long v) throws IOException {
        writeInt((int) (v >>> 32));
        writeInt((int) v);
    }

    public void writeBytes(byte[] b, int off, int len) throws IOException {
        if (nbits == 0) { out.write(b, off, len); return; }
        for (int i = 0; i < len; i++) writeBits(b[off + i], 8);
    }

    public void flushBits() throws IOException {
        if (nbits > 0) writeBits(0, 8 - nbits);
    }

    @Override public void close() throws IOException {
        flushBits();
        out.close();
    }
}
