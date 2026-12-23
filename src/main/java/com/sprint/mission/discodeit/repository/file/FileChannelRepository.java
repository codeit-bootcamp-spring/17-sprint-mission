package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.utils.SerializedFileStore;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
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
public class FileChannelRepository implements ChannelRepository {
// --- Fields ---
    private final Path DIRECTORY;
    private static final String PRE_FIX = "channel_";
    private static final String POST_FIX = ".ser";

// --- Constructors ---
    public FileChannelRepository(
            @Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory
    ) {
        this.DIRECTORY = Path.of(fileDirectory).resolve(Channel.class.getSimpleName());
    }

// --- ChannelRepository Implementation ---
    @Override
    public Channel save(Channel channel) {
        ValidationUtils.requireNonNull(channel, "channel");

        SerializedFileStore.serialize(channel, getPath(channel.getId()));
        return channel;
    }

    @Override
    public Optional<Channel> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return SerializedFileStore.deserialize(Channel.class, getPath(id));
    }

    @Override
    public List<Channel> findAllById(List<UUID> ids) {
        ValidationUtils.requireNonNull(ids, "ids");

        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<Channel> findAll() {
        return SerializedFileStore.findAllByDirectory(getPath()).stream()
                .filter(path -> path.getFileName().toString().startsWith(PRE_FIX))
                .filter(path -> path.getFileName().toString().endsWith(POST_FIX))
                .map(path -> SerializedFileStore.deserialize(Channel.class, path))
                .flatMap(Optional::stream)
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
