package org.orhean.indexer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;


public class FileLoader {
    public static String readFile(String filePath) throws IOException {
        return Files.readString(Path.of(filePath));
    }

    public static List<Path> findTextFiles(String directoryPath) throws IOException {
        try (Stream<Path> paths = Files.walk(Path.of(directoryPath))) {
            return paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".txt"))
                    .toList();
        }
    }
}
