package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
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
public class FileBinaryContentRepository implements BinaryContentRepository {
// --- Fields ---
    private final Path DIRECTORY;
    private static final String PRE_FIX = "binaryContent_";
    private static final String POST_FIX = ".ser";

// --- Constructors ---
    public FileBinaryContentRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.DIRECTORY = Path.of(fileDirectory).resolve(BinaryContent.class.getSimpleName());
    }

// --- BinaryContentRepository Implementation ---
    @Override
    public BinaryContent save(BinaryContent binaryContent) {
        ValidationUtils.requireNonNull(binaryContent, "binaryContent");

        SerializedFileStore.serialize(binaryContent, getPath(binaryContent.getId()));
        return binaryContent;
    }

    @Override
    public Optional<BinaryContent> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return SerializedFileStore.deserialize(BinaryContent.class, getPath(id));
    }

    @Override
    public List<BinaryContent> findAll() {
        return SerializedFileStore.findAllByDirectory(getPath()).stream()
                .filter(path -> path.getFileName().toString().startsWith(PRE_FIX))
                .filter(path -> path.getFileName().toString().endsWith(POST_FIX))
                .map(path -> SerializedFileStore.deserialize(BinaryContent.class, path))
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<BinaryContent> findAllByIdIn(List<UUID> ids) {
        ValidationUtils.requireNonNull(ids, "ids");

        return ids.stream()
                .map(this::findById)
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