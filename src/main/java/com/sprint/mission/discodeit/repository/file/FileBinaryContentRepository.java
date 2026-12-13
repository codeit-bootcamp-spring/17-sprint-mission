package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@Repository
public class FileBinaryContentRepository implements BinaryContentRepository {

    Path DIRECTORY;
    private final Path filePath = Path.of("file-data", "binary-contens.ser");

    FileBinaryContentRepository(){
        this.DIRECTORY = Paths.get(System.getProperty("user.dir"),
                "file-data", BinaryContent.class.getSimpleName());
    }

    @SuppressWarnings("unchecked")
    public Map<UUID, BinaryContent> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, BinaryContent>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    public void write(Map<UUID, BinaryContent> data) {
        try {
            Files.createDirectories(filePath.getParent());   // file-data 폴더가 없으면 만듭니다.
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }
    @Override
    public BinaryContent save(BinaryContent binaryContent) {
        Map<UUID, BinaryContent> data = load();
        data.put(binaryContent.getId(), binaryContent);
        write(data);
        return binaryContent;
    }

    @Override
    public Optional<BinaryContent> findById(UUID binaryContentId) {
        BinaryContent binaryContent = load().get(binaryContentId);
        return Optional.ofNullable(binaryContent);
    }

    @Override
    public List<BinaryContent> findAll() {
        return load().values().stream().toList();
    }

    @Override
    public boolean existsById(UUID binaryContentId) {
        return load().containsKey(binaryContentId);
    }

    @Override
    public BinaryContent deleteById(UUID binaryContentId) {
        Map<UUID, BinaryContent> data = load();
        BinaryContent binaryContent = data.remove(binaryContentId);
        write(data);
        return binaryContent;
    }
}
