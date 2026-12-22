package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.service.util.IOUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class FileBinaryContentRepository implements BinaryContentRepository {
    private final Path directory;

    public FileBinaryContentRepository() {
        directory = Paths.get(System.getProperty("user.dir"), "data", "binaryContent");
        IOUtils.init(directory);
    }

    @Override
    public BinaryContent save(BinaryContent binaryContent) {
        IOUtils.save(IOUtils.getFilePath(directory, binaryContent.getId()), binaryContent);
        return binaryContent;
    }

    @Override
    public List<BinaryContent> findAll() {
        return IOUtils.load(directory, BinaryContent.class);
    }

    @Override
    public Optional<BinaryContent> findById(UUID id) {
        return Optional.ofNullable(IOUtils.loadOne(IOUtils.getFilePath(directory, id),BinaryContent.class));
    }

    @Override
    public Optional<BinaryContent> findByName(String name) {
        return findAll().stream()
                .filter(x -> x.getFileName().equals(name))
                .findFirst();
    }

    @Override
    public List<BinaryContent> findAllByIdIn(List<UUID> ids) {
        return findAll().stream()
                .filter(x -> ids.contains(x.getId()))
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        IOUtils.delete(IOUtils.getFilePath(directory,id));
    }

    @Override
    public void deleteAll(){
        IOUtils.deleteAll(directory);
    }
}
