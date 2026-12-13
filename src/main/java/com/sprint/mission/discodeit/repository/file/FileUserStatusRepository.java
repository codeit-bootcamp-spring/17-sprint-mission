package com.sprint.mission.discodeit.repository.file;


import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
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
public class FileUserStatusRepository implements UserStatusRepository {
    private final Path directory;

    public FileUserStatusRepository() {
        this.directory = Paths.get(System.getProperty("user.dir"), "data", "userStatus");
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

    private UserStatus load(Path path) {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            return (UserStatus) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("UserStatus 파일을 읽을 수 없습니다: " + path, e);
        }
    }

    @Override
    public UserStatus save(UserStatus userStatus) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(resolvePath(userStatus.getId()))
        )) {
            oos.writeObject(userStatus);
        } catch (IOException e) {
            throw new UncheckedIOException("UserStatus를 저장할 수 없습니다. id=" + userStatus.getId(), e);
        }
        return userStatus;
    }

    @Override
    public Optional<UserStatus> findById(UUID id) {
        Path path = resolvePath(id);
        if (Files.notExists(path)) {
            return Optional.empty();
        }
        return Optional.of(load(path));
    }

    @Override
    public List<UserStatus> findAll() {
        try (Stream<Path> paths = Files.list(directory)) {
            return paths
                    .filter(path -> path.toString().endsWith(".ser"))
                    .map(this::load)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("UserStatus 목록을 읽을 수 없습니다.", e);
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
            throw new UncheckedIOException("UserStatus를 삭제할 수 없습니다. id=" + id, e);
        }
    }

    // 추가 메서드 (30번 JCF와 똑같음)
    @Override
    public Optional<UserStatus> findByUserId(UUID userId) {
        return findAll().stream()
                .filter(userStatus -> userStatus.getUserId().equals(userId))
                .findFirst();
    }
}
