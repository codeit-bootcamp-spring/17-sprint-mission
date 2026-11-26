package com.sprint.mission.discodeit.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class FileIoHelper {
    public static void init(Path dir) {
        if (!Files.exists(dir)) {
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static <T> void save(Path file, T data) {
        try (FileOutputStream fos = new FileOutputStream(file.toFile());
             ObjectOutputStream oos = new ObjectOutputStream(fos)) {

            oos.writeObject(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T loadOne(Path file) {
        try (FileInputStream fis = new FileInputStream(file.toFile());
             ObjectInputStream ois = new ObjectInputStream(fis)) {

            Object data = ois.readObject();

            return (T) data;

        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static void delete(Path file) {
        try
        {
            Files.deleteIfExists(file);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static <T> List<T> load (Path dir)
    {
        if (!Files.exists(dir))
            return new ArrayList<>();

        try
                (Stream<Path> stream = Files.list(dir))
        {
                return stream
                        .filter(path -> path.toString().endsWith(".ser"))
                        .map(path -> FileIoHelper.<T>loadOne(path))
                        .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
