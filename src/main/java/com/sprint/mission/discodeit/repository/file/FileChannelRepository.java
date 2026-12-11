package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.util.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "file")
public class FileChannelRepository implements ChannelRepository {
    private final FileRepository<Channel> repository;

    public FileChannelRepository(
            @Value("${discodeit.repository.file-directory:data}") String rootDir
    ) {
        this.repository = new FileRepository<Channel>(Path.of(System.getProperty("user.dir"), rootDir, "Channels"));
    }

    public Channel save(Channel channel) {
        repository.save(channel.getId(), channel);

        return channel;
    }

    public Optional<Channel> findById(UUID channelId) {
        if (!repository.isExists(channelId))
            return Optional.empty();

        return Optional.of(repository.findById(channelId));
    }

    public List<Channel> findAll() {
        return repository.findAll();
    }

    public void delete(UUID channelId) {
        repository.delete(channelId);
    }
}
