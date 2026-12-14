# CSE321 Assignment 2 – Progress Update (7 Dec 2026)

## Done so far
**Part 1 – Weighted Activity Selection** (`activity/src/ActivitySelection.java`)
- Command-line handling: `java -jar activity_<id>.jar <abs_path>`
- Input parsing (n, then `start finish weight` per line)
- Output file naming: `test1.in` → `test1_<id>.out` in the same directory
- `maxWeight()` stub. The DP is next.

**Part 2 – Huffman** (`huffman/src/`)
- `Main`: `c <path> <n>` / `d <path>` modes, output naming
  (`<id>.<n>.<name>.hc` and `extracted.<name>`), compression ratio
  (compressed / original, same as 7-zip) and timing output
- Class structure:
  - `Symbol`: n-byte group usable as a HashMap key
  - `FrequencyCounter`: pass 1, collects statistics (TODO)
  - `HuffmanNode`, `HuffmanTree`: tree + codewords (TODO)
  - `BitOutputStream` / `BitInputStream`: bit-level I/O (TODO)
  - `Compressor`: header + pass 2 encoding (TODO)
  - `Decompressor`: header parsing + decoding (TODO)
- `build.sh <id>`: builds both runnable jars with the source files included

## Next steps
1. Implement the O(n lg n) DP for Part 1 and test on small inputs
2. Bit I/O + frequency counting
3. Huffman tree, code table, header format
4. Round-trip tests (compress → decompress → compare) on small files, n = 1..5
5. Performance work for the large `gbbct10_old.seq` file
6. Experiments vs 7-zip + report

## Build
```
./build.sh <id>
java -jar activity_<id>.jar /abs/path/tests/test1.in
java -jar huffman_<id>.jar c /abs/path/file 2
java -jar huffman_<id>.jar d /abs/path/<id>.2.file.hc
```
