import java.io.*;
import java.nio.file.*;

public class Main {

    static final String ID = "23010270";

    public static void main(String[] args) throws IOException {
        if (args.length < 2) { usage(); return; }
        String mode = args[0];
        Path input = Paths.get(args[1]).toAbsolutePath();

        if (mode.equals("c")) {
            if (args.length != 3) { usage(); return; }
            int n = Integer.parseInt(args[2]);
            if (n < 1) throw new IllegalArgumentException("n must be >= 1");
            Path out = compressedPath(input, n);

            long t0 = System.nanoTime();
            new Compressor(n).compress(input, out);
            long t1 = System.nanoTime();

            long orig = Files.size(input), comp = Files.size(out);
            double ratio = orig == 0 ? 0 : (double) comp / orig;
            System.out.printf("Compressed -> %s%n", out);
            System.out.printf("Compression ratio: %.4f (%.2f%%)%n", ratio, ratio * 100);
            System.out.printf("Compression time: %.3f s%n", (t1 - t0) / 1e9);

        } else if (mode.equals("d")) {
            Path out = extractedPath(input);

            long t0 = System.nanoTime();
            new Decompressor().decompress(input, out);
            long t1 = System.nanoTime();

            System.out.printf("Extracted -> %s%n", out);
            System.out.printf("Decompression time: %.3f s%n", (t1 - t0) / 1e9);
        } else {
            usage();
        }
    }

    static Path compressedPath(Path input, int n) {
        return input.resolveSibling(ID + "." + n + "." + input.getFileName() + ".hc");
    }

    static Path extractedPath(Path input) {
        String name = input.getFileName().toString();
        if (name.endsWith(".hc")) name = name.substring(0, name.length() - 3);
        return input.resolveSibling("extracted." + name);
    }

    static void usage() {
        System.err.println("Usage:");
        System.err.println("  java -jar huffman_" + ID + ".jar c <absolute_path_to_input_file> <n>");
        System.err.println("  java -jar huffman_" + ID + ".jar d <absolute_path_to_input_file>");
    }
}
