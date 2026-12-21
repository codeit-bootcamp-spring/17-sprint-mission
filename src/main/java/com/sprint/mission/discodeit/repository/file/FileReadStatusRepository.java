package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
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
public class FileReadStatusRepository implements ReadStatusRepository {
// --- Fields ---
    private final Path DIRECTORY;
    private static final String PRE_FIX = "readStatus_";
    private static final String POST_FIX = ".ser";

// --- Constructors ---
    public FileReadStatusRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.DIRECTORY = Path.of(fileDirectory).resolve(ReadStatus.class.getSimpleName());
    }

// --- ReadStatusRepository Implementation ---
    @Override
    public ReadStatus save(ReadStatus readStatus) {
        ValidationUtils.requireNonNull(readStatus, "readStatus");

        SerializedFileStore.serialize(readStatus, getPath(readStatus.getId()));
        return readStatus;
    }

    @Override
    public Optional<ReadStatus> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return SerializedFileStore.deserialize(ReadStatus.class, getPath(id));
    }

    @Override
    public List<ReadStatus> findAll() {
        return SerializedFileStore.findAllByDirectory(getPath()).stream()
                .filter(path -> path.getFileName().toString().startsWith(PRE_FIX))
                .filter(path -> path.getFileName().toString().endsWith(POST_FIX))
                .map(path -> SerializedFileStore.deserialize(ReadStatus.class, path))
                .flatMap(Optional::stream)
                .toList();
    }
    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        ValidationUtils.requireNonNull(userId, "userId");

        return findAll().stream()
                .filter(entity -> userId.equals(entity.getUserId()))
                .toList();
    }

    @Override
    public List<ReadStatus> findAllByChannelId(UUID channelId) {
        ValidationUtils.requireNonNull(channelId, "channelId");

        return findAll().stream()
                .filter(entity -> channelId.equals(entity.getChannelId()))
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
