package huffman;

import java.io.File;

class FileNames {

    static String extension(File file) {
        int dot = file.getName().lastIndexOf('.');
        return dot <= 0 ? "" : file.getName().substring(dot + 1);
    }

    static String withoutExtension(File file) {
        int dot = file.getName().lastIndexOf('.');
        return dot <= 0 ? file.getName() : file.getName().substring(0, dot);
    }
}
