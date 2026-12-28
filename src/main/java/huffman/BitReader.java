package huffman;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

class BitReader {

    private final InputStream in;
    private int buffer;
    private int left;

    BitReader(InputStream in) {
        this.in = in;
    }

    int read() throws IOException {
        if (left == 0) {
            buffer = in.read();
            if (buffer == -1)
                throw new EOFException("The compressed file ends too early");
            left = 8;
        }
        return (buffer >>> --left) & 1;
    }

    byte readByte() throws IOException {
        int value = 0;
        for (int i = 0; i < 8; i++)
            value = (value << 1) | read();
        return (byte) value;
    }
}
