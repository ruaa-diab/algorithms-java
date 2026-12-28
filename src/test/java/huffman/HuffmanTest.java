package huffman;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class HuffmanTest {

    @TempDir
    Path folder;

    @Test
    void textComesBackAndGetsSmaller() throws IOException {
        byte[] text = "the quick brown fox jumps over the lazy dog\n".repeat(500).getBytes(StandardCharsets.UTF_8);
        File compressed = checkRoundTrip("notes.txt", text);
        assertTrue(compressed.length() < text.length * 0.6);
    }

    @Test
    void emptyFile() throws IOException {
        checkRoundTrip("empty.txt", new byte[0]);
    }

    @Test
    void oneByteRepeated() throws IOException {
        checkRoundTrip("same.txt", "aaaaaaaaaaa".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void zerosAtTheEndAreKept() throws IOException {
        checkRoundTrip("zeros.bin", new byte[]{5, 9, 5, 1, 0, 0, 0, 0, 0, 0});
    }

    @Test
    void nameWithDotsOrNoExtension() throws IOException {
        checkRoundTrip("my.report.v2.txt", new byte[]{1, 2, 3});
        checkRoundTrip("README", new byte[]{1, 2, 3});
    }

    @Test
    void randomFiles() throws IOException {
        Random random = new Random(2);
        for (int i = 0; i < 500; i++) {
            byte[] data = new byte[random.nextInt(400)];
            random.nextBytes(data);
            checkRoundTrip("random.bin", data);
        }
    }

    @Test
    void rejectsTheWrongFiles() throws IOException {
        Path text = Files.writeString(folder.resolve("a.txt"), "hello");
        assertThrows(IllegalArgumentException.class, () -> new HuffmanDecompressor().setCompressedFile(text.toFile()));

        Path broken = Files.writeString(folder.resolve("a.huf"), "this was never compressed");
        HuffmanDecompressor decompressor = new HuffmanDecompressor();
        decompressor.setCompressedFile(broken.toFile());
        assertThrows(IOException.class, decompressor::decompress);
    }

    private File checkRoundTrip(String name, byte[] data) throws IOException {
        Path original = Files.write(folder.resolve(name), data);

        HuffmanCompressor compressor = new HuffmanCompressor();
        compressor.setOriginalFile(original.toFile());
        compressor.compress();

        HuffmanDecompressor decompressor = new HuffmanDecompressor();
        decompressor.setCompressedFile(compressor.getCompressedFile());
        decompressor.decompress();

        assertArrayEquals(data, Files.readAllBytes(decompressor.getDecompressedFile().toPath()));
        return compressor.getCompressedFile();
    }
}
