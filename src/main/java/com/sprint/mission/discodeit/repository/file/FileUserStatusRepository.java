package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.utils.SerializedFileStore;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "file")
public class FileUserStatusRepository implements UserStatusRepository {
// --- Fields ---
    private final Path DIRECTORY;
    private static final String PRE_FIX = "userStatus_";
    private static final String POST_FIX = ".ser";

// --- Constructors ---
    public FileUserStatusRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.DIRECTORY = Path.of(fileDirectory).resolve(UserStatus.class.getSimpleName());
    }

// --- UserStatusRepository Implementation ---
    @Override
    public UserStatus save(UserStatus userStatus) {
        ValidationUtils.requireNonNull(userStatus, "userStatus");

        SerializedFileStore.serialize(userStatus, getPath(userStatus.getId()));
        return userStatus;
    }

    @Override
    public Optional<UserStatus> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

       return SerializedFileStore.deserialize(UserStatus.class, getPath(id));
    }

    @Override
    public Optional<UserStatus> findByUserId(UUID userId) {
        ValidationUtils.requireNonNull(userId, "userId");

        return findAll().stream()
                .filter(entity -> userId.equals(entity.getUserId()))
                .findFirst();
    }

    @Override
    public List<UserStatus> findAll() {
        return SerializedFileStore.findAllByDirectory(getPath()).stream()
                .filter(path -> path.getFileName().toString().startsWith(PRE_FIX))
                .filter(path -> path.getFileName().toString().endsWith(POST_FIX))
                .map(path -> SerializedFileStore.deserialize(UserStatus.class, path))
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return findById(id).isPresent();
    }

    @Override
    public void deleteById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        SerializedFileStore.deleteFile(getPath(id));
    }

// --- Private Methods ---
    private Path getPath() {
        return DIRECTORY;
    }

    private Path getPath(UUID id) {
        return getPath().resolve(PRE_FIX + id + POST_FIX);
    }
}