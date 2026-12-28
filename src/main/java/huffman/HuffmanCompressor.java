package huffman;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Compresses a file into a .huf file:
 * the original extension, the original size, the size of the tree in bits, the tree, then the data.
 */
public class HuffmanCompressor {

    private static final int BYTE_RANGE = 256;

    private File originalFile;
    private File compressedFile;
    private HNode root;
    private long[] frequencies;
    private String[] codes;

    public void setOriginalFile(File file) {
        if (file == null || !file.isFile())
            throw new IllegalArgumentException("That file doesn't exist.");
        if (FileNames.extension(file).equalsIgnoreCase("huf"))
            throw new IllegalArgumentException("This file is already compressed.");
        originalFile = file;
        compressedFile = new File(file.getAbsoluteFile().getParentFile(), FileNames.withoutExtension(file) + ".huf");
    }

    public File getOriginalFile() {
        return originalFile;
    }

    public File getCompressedFile() {
        return compressedFile;
    }

    public void compress() throws IOException {
        if (originalFile == null)
            throw new IllegalArgumentException("No file to compress.");

        countFrequencies();
        buildTree();
        codes = new String[BYTE_RANGE];
        if (root != null)
            // with only one kind of byte the root is a leaf, and it still needs a code of one bit
            generateCodes(root, root.isLeaf() ? "0" : "");

        try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(compressedFile)))) {
            writeHeader(out);
            writeData(out);
        }
    }

    private void countFrequencies() throws IOException {
        frequencies = new long[BYTE_RANGE];
        try (InputStream in = new BufferedInputStream(new FileInputStream(originalFile))) {
            int b;
            while ((b = in.read()) != -1)
                frequencies[b]++;
        }
    }

    // Joins the two rarest nodes again and again until one tree is left.
    private void buildTree() {
        MinHeap<HNode> heap = new MinHeap<>(BYTE_RANGE);
        for (int i = 0; i < BYTE_RANGE; i++)
            if (frequencies[i] > 0)
                heap.add(new HNode(frequencies[i], (byte) i));

        while (heap.getSize() > 1)
            heap.add(new HNode(heap.removeMin(), heap.removeMin()));

        root = heap.getSize() == 0 ? null : heap.removeMin();
    }

    // Left is 0 and right is 1.
    private void generateCodes(HNode node, String code) {
        if (node.isLeaf()) {
            codes[node.getByteVal() & 0xFF] = code;
            return;
        }
        generateCodes(node.getLeft(), code + "0");
        generateCodes(node.getRight(), code + "1");
    }

    private void writeHeader(DataOutputStream out) throws IOException {
        out.writeUTF(FileNames.extension(originalFile));
        out.writeLong(originalSize());
        out.writeInt(treeSizeInBits(root));
        BitWriter bits = new BitWriter(out);
        writeTree(root, bits);
        bits.finishByte();
    }

    // Post-order: a leaf is a 1 and its byte, a parent is a 0 after both of its children.
    private void writeTree(HNode node, BitWriter bits) throws IOException {
        if (node == null)
            return;
        writeTree(node.getLeft(), bits);
        writeTree(node.getRight(), bits);
        if (node.isLeaf()) {
            bits.write(1);
            bits.writeByte(node.getByteVal());
        } else {
            bits.write(0);
        }
    }

    private void writeData(DataOutputStream out) throws IOException {
        BitWriter bits = new BitWriter(out);
        try (InputStream in = new BufferedInputStream(new FileInputStream(originalFile))) {
            int b;
            while ((b = in.read()) != -1) {
                String code = codes[b];
                for (int i = 0; i < code.length(); i++)
                    bits.write(code.charAt(i) - '0');
            }
        }
        bits.finishByte();
    }

    private long originalSize() {
        long size = 0;
        for (long frequency : frequencies)
            size += frequency;
        return size;
    }

    private int treeSizeInBits(HNode node) {
        if (node == null)
            return 0;
        return node.isLeaf() ? 9 : 1 + treeSizeInBits(node.getLeft()) + treeSizeInBits(node.getRight());
    }

    /** One row for each byte in the file, for the table. */
    public List<HuffmanData> getCodeTable() {
        List<HuffmanData> table = new ArrayList<>();
        for (int i = 0; i < BYTE_RANGE; i++)
            if (frequencies[i] > 0)
                table.add(new HuffmanData((byte) i, frequencies[i], codes[i]));
        return table;
    }

    public String describeHeader() {
        StringBuilder text = new StringBuilder();
        text.append("Original extension: ").append(FileNames.extension(originalFile)).append('\n')
                .append("Original size in bytes: ").append(originalSize()).append('\n')
                .append("Tree size in bits: ").append(treeSizeInBits(root)).append('\n')
                .append("Tree:\n");
        describeTree(root, text);
        return text.toString();
    }

    private void describeTree(HNode node, StringBuilder text) {
        if (node == null)
            return;
        describeTree(node.getLeft(), text);
        describeTree(node.getRight(), text);
        if (node.isLeaf()) {
            String bits = Integer.toBinaryString(node.getByteVal() & 0xFF);
            text.append("1 ").append("0".repeat(8 - bits.length())).append(bits).append("   ");
        } else {
            text.append("0   ");
        }
    }
}
