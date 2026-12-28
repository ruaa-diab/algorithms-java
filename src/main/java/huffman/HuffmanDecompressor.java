package huffman;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/** Turns a .huf file back into the original. */
public class HuffmanDecompressor {

    private static final int MAX_TREE_BITS = 256 * 9 + 255;

    private File compressedFile;
    private File decompressedFile;

    public void setCompressedFile(File file) {
        if (file == null || !file.isFile())
            throw new IllegalArgumentException("That file doesn't exist.");
        if (!FileNames.extension(file).equalsIgnoreCase("huf"))
            throw new IllegalArgumentException("Choose a .huf file.");
        compressedFile = file;
    }

    public File getDecompressedFile() {
        return decompressedFile;
    }

    public void decompress() throws IOException {
        if (compressedFile == null)
            throw new IllegalArgumentException("No file to decompress.");

        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(compressedFile)))) {
            String extension = in.readUTF();
            long originalSize = in.readLong();
            int treeBits = in.readInt();
            if (originalSize < 0 || treeBits < 0 || treeBits > MAX_TREE_BITS || extension.contains("/") || extension.contains("\\"))
                throw new IOException("This isn't a valid .huf file.");
            HNode root = readTree(new BitReader(in), treeBits);
            if (root == null && originalSize > 0)
                throw new IOException("This isn't a valid .huf file.");

            // the underscore keeps the original file from being overwritten
            String name = FileNames.withoutExtension(compressedFile) + "_" + (extension.isEmpty() ? "" : "." + extension);
            decompressedFile = new File(compressedFile.getAbsoluteFile().getParentFile(), name);
            try (OutputStream out = new BufferedOutputStream(new FileOutputStream(decompressedFile))) {
                writeOriginal(new BitReader(in), root, originalSize, out);
            }
        }
    }

    // The tree was written in post-order, so a stack is enough to build it again.
    private HNode readTree(BitReader bits, int treeBits) throws IOException {
        if (treeBits == 0)
            return null;
        ArrayStack<HNode> stack = new ArrayStack<>(256);
        try {
            int read = 0;
            while (read < treeBits) {
                if (bits.read() == 1) {
                    stack.push(new HNode(0, bits.readByte()));
                    read += 9;
                } else {
                    HNode right = stack.pop();
                    HNode left = stack.pop();
                    stack.push(new HNode(left, right));
                    read++;
                }
            }
            return stack.pop();
        } catch (IllegalStateException e) {
            throw new IOException("This isn't a valid .huf file.", e);
        }
    }

    // Stops after the original number of bytes, so the zeros that fill the last byte are never read as data.
    private void writeOriginal(BitReader bits, HNode root, long originalSize, OutputStream out) throws IOException {
        for (long i = 0; i < originalSize; i++) {
            HNode node = root;
            if (root.isLeaf())
                bits.read();
            while (!node.isLeaf())
                node = bits.read() == 0 ? node.getLeft() : node.getRight();
            out.write(node.getByteVal());
        }
    }
}
