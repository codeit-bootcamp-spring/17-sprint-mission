package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.utils.SerializedFileStore;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "file")
public class FileMessageRepository implements MessageRepository {
    private final Path DIRECTORY;
    private static final String PRE_FIX = "message_";
    private static final String POST_FIX = ".ser";


    public FileMessageRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.DIRECTORY = Path.of(fileDirectory).resolve(Message.class.getSimpleName());
    }

    @Override
    public Message save(Message entity) {
        Objects.requireNonNull(entity, "Message는 null일 수 없음.");

        return SerializedFileStore.serialize(entity, getPath(entity.getId()));
    }

    @Override
    public Message findById(UUID id) {
        return SerializedFileStore.deserialize(Message.class, getPath(id));
    }

    @Override
    public List<Message> findAllById(List<UUID> ids) {
        return ids.stream()
                .map(this::getPath)
                .map(path -> SerializedFileStore.deserialize(Message.class, path))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<Message> findAll() {
        return SerializedFileStore.findAllByDirectory(getPath()).stream()
                .filter(path -> path.getFileName().toString().startsWith(PRE_FIX))
                .filter(path -> path.getFileName().toString().endsWith(POST_FIX))
                .map(path -> SerializedFileStore.deserialize(Message.class, path))
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public boolean delete(UUID id) {
        return SerializedFileStore.deleteFile(getPath(id));
    }

    @Override
    public List<Message> findAllByChannelId(UUID channelId) {
        return findAll().stream()
                .filter(message -> channelId.equals(message.getChannelId()))
                .toList();
    }

    private Path getPath() {
        return DIRECTORY;
    }

    private Path getPath(UUID id) {
        return getPath().resolve(PRE_FIX + id + POST_FIX);
    }
}
