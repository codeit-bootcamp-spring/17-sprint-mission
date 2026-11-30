package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.util.FileUtils;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class FileChannelRepository implements ChannelRepository {
    // 채널 객체를 저장할 디렉터리 경로
    private final Path path;

    public FileChannelRepository() {
        this.path = Paths.get(
                System.getProperty("user.dir"),
                "file-data",
                "channels.ser"
        );
    }

    @Override
    public boolean exists(UUID channelId) {
        Map<UUID, Channel> data = FileUtils.load(path);
        return data.containsKey(channelId);
    }

    @Override
    public Optional<Channel> find(UUID channelId) {
        Map<UUID, Channel> data = FileUtils.load(path);
        return Optional.ofNullable(data.get(channelId));
    }

    @Override
    public List<Channel> findAll() {
        Map<UUID, Channel> data = FileUtils.load(path);
        return new ArrayList<>(data.values());
    }

    @Override
    public Channel save(Channel channel) {
        Map<UUID, Channel> data = FileUtils.load(path);
        data.put(channel.getId(), channel);
        FileUtils.save(path, data);
        return channel;
    }

    @Override
    public void delete(UUID channelId) {
        Map<UUID, Channel> data = FileUtils.load(path);
        data.remove(channelId);
        FileUtils.save(path, data);
    }
}
