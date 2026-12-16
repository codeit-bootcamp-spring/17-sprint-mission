package com.sprint.mission.discodeit.repository.file;




import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public abstract class AbstractFileRepository<T> {
    protected final Path filePath;

    protected AbstractFileRepository(Path filePath) {
        this.filePath = filePath;
    }
    @SuppressWarnings("unchecked")
    protected Map<UUID, T> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, T>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다. : " + filePath, e);
        }
    }

    protected void write(Map<UUID, T> data) {
        try {
            Files.createDirectories(filePath.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다. : " + filePath, e);
        }
    }
}
