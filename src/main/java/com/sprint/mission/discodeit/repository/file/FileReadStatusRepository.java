package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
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
public class FileReadStatusRepository implements ReadStatusRepository {
    private final Path directory;

    public FileReadStatusRepository() {
        this.directory = Paths.get(System.getProperty("user.dir"), "data", "readStatus");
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

    private ReadStatus load(Path path) {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            return (ReadStatus) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("ReadStatus 파일을 읽을 수 없습니다: " + path, e);
        }
    }

    @Override
    public ReadStatus save(ReadStatus readStatus) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(resolvePath(readStatus.getId()))
        )) {
            oos.writeObject(readStatus);
        } catch (IOException e) {
            throw new UncheckedIOException("ReadStatus를 저장할 수 없습니다. id=" + readStatus.getId(), e);
        }
        return readStatus;
    }

    @Override
    public Optional<ReadStatus> findById(UUID id) {
        Path path = resolvePath(id);
        if (Files.notExists(path)) {
            return Optional.empty();
        }
        return Optional.of(load(path));
    }

    @Override
    public List<ReadStatus> findAll() {
        try (Stream<Path> paths = Files.list(directory)) {
            return paths
                    .filter(path -> path.toString().endsWith(".ser"))
                    .map(this::load)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("ReadStatus 목록을 읽을 수 없습니다.", e);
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
            throw new UncheckedIOException("ReadStatus를 삭제할 수 없습니다. id=" + id, e);
        }
    }

    // 추가 메서드 (30번 JCF와 똑같음)
    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        return findAll().stream()
                .filter(readStatus -> readStatus.getUserId().equals(userId))
                .toList();
    }

    @Override
    public List<ReadStatus> findAllByChannelId(UUID channelId) {
        return findAll().stream()
                .filter(readStatus -> readStatus.getChannelId().equals(channelId))
                .toList();
    }
}