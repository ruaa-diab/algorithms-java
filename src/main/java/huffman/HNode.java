package huffman;

/** A node of the Huffman tree. Only the leaves stand for a byte. */
public class HNode implements Comparable<HNode> {

    private final long freq;
    private final byte byteVal;
    private final HNode left, right;

    public HNode(long freq, byte byteVal) {
        this.freq = freq;
        this.byteVal = byteVal;
        this.left = null;
        this.right = null;
    }

    public HNode(HNode left, HNode right) {
        this.freq = left.freq + right.freq;
        this.byteVal = 0;
        this.left = left;
        this.right = right;
    }

    public long getFreq() {
        return freq;
    }

    public byte getByteVal() {
        return byteVal;
    }

    public HNode getLeft() {
        return left;
    }

    public HNode getRight() {
        return right;
    }

    public boolean isLeaf() {
        return left == null;
    }

    @Override
    public int compareTo(HNode other) {
        return Long.compare(freq, other.freq);
    }
}
