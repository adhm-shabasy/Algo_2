import java.util.Arrays;

public final class SymbolTable {
    final int n;
    int size;
    byte[] keys;
    long[] freq;

    private int[] slots;
    private int mask;

    public SymbolTable(int n) {
        this.n = n;
        slots = new int[1 << 10];
        mask = slots.length - 1;
        keys = new byte[0];
        freq = new long[0];
    }

    private int hash(byte[] b, int off) {
        int h = 0;
        for (int i = 0; i < n; i++) h = h * 31 + b[off + i];
        h *= 0x9E3779B9;
        return h ^ (h >>> 16);
    }

    private boolean same(int id, byte[] b, int off) {
        return Arrays.equals(keys, id * n, id * n + n, b, off, off + n);
    }

    public void add(byte[] b, int off) {
        int s = hash(b, off) & mask;
        while (true) {
            int v = slots[s];
            if (v == 0) break;
            if (same(v - 1, b, off)) { freq[v - 1]++; return; }
            s = (s + 1) & mask;
        }
        if (size == freq.length) {
            long want = size == 0 ? Math.max(1, Math.min(256, (1 << 20) / n)) : (long) size * 2;
            long newCap = Math.min(want, Integer.MAX_VALUE / n);
            if (newCap <= size) throw new IllegalStateException("Too many distinct symbols for n = " + n);
            freq = Arrays.copyOf(freq, (int) newCap);
            keys = Arrays.copyOf(keys, (int) newCap * n);
        }
        System.arraycopy(b, off, keys, size * n, n);
        freq[size] = 1;
        slots[s] = ++size;
        if (size * 2 > slots.length) grow();
    }

    public int find(byte[] b, int off) {
        int s = hash(b, off) & mask;
        while (true) {
            int v = slots[s];
            if (v == 0) return -1;
            if (same(v - 1, b, off)) return v - 1;
            s = (s + 1) & mask;
        }
    }

    private void grow() {
        slots = new int[slots.length * 2];
        mask = slots.length - 1;
        for (int id = 0; id < size; id++) {
            int s = hash(keys, id * n) & mask;
            while (slots[s] != 0) s = (s + 1) & mask;
            slots[s] = id + 1;
        }
    }
}
