package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "file")
@Repository
public class FileBinaryContentRepository implements BinaryContentRepository {

    private final Path DIRECTORY;
    private final String EXTENSION = ".ser";

    public FileBinaryContentRepository(@Value("${discodeit.repository.file-directory:file-data}") String fileDirectory){
        this.DIRECTORY = Paths.get(System.getProperty("user.dir"),
                fileDirectory, BinaryContent.class.getSimpleName());
    }

    @SuppressWarnings("unchecked")
    public Map<UUID, BinaryContent> load() {
        Path filePath = DIRECTORY.resolve("binary-contents"+EXTENSION);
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
            Files.createDirectories(DIRECTORY);
            Path filePath = DIRECTORY.resolve("binary-contents"+EXTENSION);

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + DIRECTORY, e);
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
