package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.utils.SerializedFileStore;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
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
public class FileMessageRepository implements MessageRepository {
// --- Fields ---
    private final Path DIRECTORY;
    private static final String PRE_FIX = "message_";
    private static final String POST_FIX = ".ser";

// --- Constructors ---
    public FileMessageRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.DIRECTORY = Path.of(fileDirectory).resolve(Message.class.getSimpleName());
    }

// --- MessageRepository Implementation ---
    @Override
    public Message save(Message message) {
        ValidationUtils.requireNonNull(message, "message");

        SerializedFileStore.serialize(message, getPath(message.getId()));
        return message;
    }

    @Override
    public Optional<Message> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return SerializedFileStore.deserialize(Message.class, getPath(id));
    }

    @Override
    public List<Message> findAllById(List<UUID> ids) {
        ValidationUtils.requireNonNull(ids, "ids");

        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<Message> findAll() {
        return SerializedFileStore.findAllByDirectory(getPath()).stream()
                .filter(path -> path.getFileName().toString().startsWith(PRE_FIX))
                .filter(path -> path.getFileName().toString().endsWith(POST_FIX))
                .map(path -> SerializedFileStore.deserialize(Message.class, path))
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<Message> findAllByChannelId(UUID channelId) {
        ValidationUtils.requireNonNull(channelId, "channelId");

        return findAll().stream()
                .filter(message -> channelId.equals(message.getChannelId()))
                .toList();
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
