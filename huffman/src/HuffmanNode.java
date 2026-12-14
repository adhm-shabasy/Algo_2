public class HuffmanNode implements Comparable<HuffmanNode> {
    final long freq;
    final int symbol;
    final HuffmanNode left, right;

    HuffmanNode(int symbol, long freq) {
        this.symbol = symbol; this.freq = freq; this.left = null; this.right = null;
    }

    HuffmanNode(HuffmanNode left, HuffmanNode right) {
        this.symbol = -1; this.left = left; this.right = right;
        this.freq = left.freq + right.freq;
    }

    boolean isLeaf() { return symbol >= 0; }

    @Override public int compareTo(HuffmanNode o) { return Long.compare(freq, o.freq); }
}
