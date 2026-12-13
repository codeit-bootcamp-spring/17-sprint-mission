package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

@Repository
public class FileBinaryContentRepository implements BinaryContentRepository {
    private final Path directory;

    public FileBinaryContentRepository() {
        this.directory = Paths.get(System.getProperty("user.dir"), "data", "binaryContent");
        init();
    }

    private void init() {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("저장 폴더를 만들 수 없습니다: " + directory, e);
        }
    }

    private Path resolvePath(UUID id) {
        return directory.resolve(id + ".ser");
    }

    private BinaryContent load(Path path) {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            return (BinaryContent) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("BinaryContent 파일을 읽을 수 없습니다: " + path, e);
        }
    }

    @Override
    public BinaryContent save(BinaryContent binaryContent) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(resolvePath(binaryContent.getId()))
        )) {
            oos.writeObject(binaryContent);
        } catch (IOException e) {
            throw new UncheckedIOException("BinaryContent를 저장할 수 없습니다. id=" + binaryContent.getId(), e);
        }
        return binaryContent;
    }

    @Override
    public Optional<BinaryContent> findById(UUID id) {
        Path path = resolvePath(id);
        if (Files.notExists(path)) {
            return Optional.empty();
        }
        return Optional.of(load(path));
    }

    @Override
    public List<BinaryContent> findAll() {
        try (Stream<Path> paths = Files.list(directory)) {
            return paths
                    .filter(path -> path.toString().endsWith(".ser"))
                    .map(this::load)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("BinaryContent 목록을 읽을 수 없습니다.", e);
        }
    }

    @Override
    public boolean existsById(UUID id) {
        return Files.exists(resolvePath(id));
    }

    @Override
    public void deleteById(UUID id) {
        try {
            Files.deleteIfExists(resolvePath(id));
        } catch (IOException e) {
            throw new UncheckedIOException("BinaryContent를 삭제할 수 없습니다. id=" + id, e);
        }
    }
}