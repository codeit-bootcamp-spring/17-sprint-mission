package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Path;
import java.util.*;

@Repository
@ConditionalOnProperty(name= "discodeit.repository.type",
havingValue = "file")
public class FileBinaryContentRepository
        extends AbstractFileRepository<BinaryContent> implements BinaryContentRepository {

    public FileBinaryContentRepository(@Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory) {
        super(Path.of(fileDirectory, "binary-content.ser"));
    }

    @Override
    public BinaryContent save(BinaryContent binaryContent) {
        Map<UUID, BinaryContent> data = load();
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
        // 교안: 각 id로 findById를 호출하고, 없는 id는 건너뛴다
        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }
}