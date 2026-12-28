package huffman;

import java.io.IOException;
import java.io.OutputStream;

/** Collects bits and writes them out one byte at a time. */
class BitWriter {

    private final OutputStream out;
    private int buffer;
    private int count;

    BitWriter(OutputStream out) {
        this.out = out;
    }

    void write(int bit) throws IOException {
        buffer = (buffer << 1) | bit;
        if (++count == 8) {
            out.write(buffer);
            buffer = 0;
            count = 0;
        }
    }

    void writeByte(int value) throws IOException {
        for (int i = 7; i >= 0; i--)
            write((value >>> i) & 1);
    }

    /** Fills the last byte with zeros, so the next thing starts on a new byte. */
    void finishByte() throws IOException {
        while (count != 0)
            write(0);
    }
}
