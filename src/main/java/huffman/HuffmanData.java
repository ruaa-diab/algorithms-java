package huffman;

/** One row of the code table. */
public record HuffmanData(byte value, long frequency, String code) {

    public String character() {
        int c = value & 0xFF;
        return c > 32 && c < 127 ? String.valueOf((char) c) : "";
    }
}
