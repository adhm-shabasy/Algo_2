import java.util.*;

public class HuffmanTree {

    static final int MAX_CODE_LEN = 56;

    public static HuffmanNode build(long[] freq, int k) {
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>(Math.max(1, k));
        for (int i = 0; i < k; i++) pq.add(new HuffmanNode(i, freq[i]));
        while (pq.size() > 1) {
            HuffmanNode a = pq.poll();
            HuffmanNode b = pq.poll();
            pq.add(new HuffmanNode(a, b));
        }
        return pq.poll();
    }

    public static int[] codeLengths(long[] freq, int k) {
        int[] len = new int[k];
        if (k == 0) return len;
        if (k == 1) { len[0] = 1; return len; }

        HuffmanNode root = build(freq, k);
        ArrayDeque<HuffmanNode> nodes = new ArrayDeque<>();
        ArrayDeque<Integer> depths = new ArrayDeque<>();
        nodes.push(root); depths.push(0);
        while (!nodes.isEmpty()) {
            HuffmanNode x = nodes.pop();
            int d = depths.pop();
            if (x.isLeaf()) {
                if (d > MAX_CODE_LEN) throw new IllegalStateException("Code longer than " + MAX_CODE_LEN + " bits");
                len[x.symbol] = d;
            } else {
                nodes.push(x.left);  depths.push(d + 1);
                nodes.push(x.right); depths.push(d + 1);
            }
        }
        return len;
    }

    public static int[] canonicalOrder(int[] len, int maxLen) {
        int[] start = new int[maxLen + 2];
        for (int l : len) start[l + 1]++;
        for (int l = 1; l <= maxLen + 1; l++) start[l] += start[l - 1];
        int[] order = new int[len.length];
        for (int id = 0; id < len.length; id++) order[start[len[id]]++] = id;
        return order;
    }

    public static int[] countPerLength(int[] len, int maxLen) {
        int[] count = new int[maxLen + 1];
        for (int l : len) count[l]++;
        return count;
    }

    public static long[] assignCodes(int[] len, int[] order) {
        long[] code = new long[len.length];
        long next = 0;
        int prevLen = order.length == 0 ? 0 : len[order[0]];
        for (int id : order) {
            next <<= (len[id] - prevLen);
            prevLen = len[id];
            code[id] = next++;
        }
        return code;
    }
}
