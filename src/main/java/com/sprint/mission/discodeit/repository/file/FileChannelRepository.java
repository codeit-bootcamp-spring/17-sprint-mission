package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Path;
import java.util.*;
@Repository
@ConditionalOnProperty(name= "discodeit.repository.type",
        havingValue = "file")
public class FileChannelRepository extends AbstractFileRepository<Channel> implements ChannelRepository {

    public FileChannelRepository(@Value("${discodeit.repository.file-directory:.discodeit}") String fileDirectory) {
        super(Path.of(fileDirectory, "channel.ser"));
    }

    @Override
    public Channel save(Channel channel) {
        Map<UUID, Channel> data = load();
        data.put(channel.getId(), channel);
        write(data);
        return channel;
    }
    @Override
    public Optional<Channel> findById(UUID id) {
        return Optional.ofNullable(load().get(id));
    }
    @Override
    public List<Channel> findAll() {
        return new ArrayList<>(load().values());
    }
    @Override
    public boolean existsById(UUID id) {
        return load().containsKey(id);
    }
    @Override
    public void deleteById(UUID id) {
        Map<UUID, Channel> data = load();
        data.remove(id);
        write(data);
    }
}