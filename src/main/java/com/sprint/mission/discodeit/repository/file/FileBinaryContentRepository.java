package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
@Repository
@ConditionalOnProperty(
        prefix = "discodeit.repository",
        name = "type",
        havingValue = "file"
)
public class FileBinaryContentRepository implements BinaryContentRepository{

    private final Path filePath;

    public FileBinaryContentRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.filePath = Path.of(
                System.getProperty("user.dir"),
                fileDirectory,
                BinaryContent.class.getSimpleName(),
                "binary-contents.ser"
        );
    }
    @SuppressWarnings("unchecked")
    private Map<UUID, BinaryContent> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, BinaryContent>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    private void write(Map<UUID, BinaryContent> data) {
        try {
            Files.createDirectories(filePath.getParent());

            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public BinaryContent save(BinaryContent binaryContent) {
        Map<UUID, BinaryContent> data  = load();

        data.put(binaryContent.getId(), binaryContent);
        write(data);

        return binaryContent;
    }

    @Override
    public Optional<BinaryContent> findById(UUID id) {
        return Optional.ofNullable(load().get(id));
    }

    @Override
    public List<BinaryContent> findAll() {
        return new ArrayList<>(load().values());
    }

    @Override
    public boolean existsById(UUID id) {
        return load().containsKey(id);
    }

    @Override
    public void deleteById(UUID id) {
        Map<UUID, BinaryContent> data = load();

        data.remove(id);
        write(data);
    }
    @Override
    public List<BinaryContent> findAllByIdIn(List<UUID> ids) {
        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }
}