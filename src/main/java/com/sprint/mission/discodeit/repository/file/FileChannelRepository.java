package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class FileChannelRepository implements ChannelRepository {

    private final Path filePath = Path.of("file-data", "channels.ser");

    @SuppressWarnings("unchecked")
    public Map<UUID, Channel> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, Channel>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    // 채널 Map 전체를 파일에 기록
    public void write(Map<UUID, Channel> data) {
        try {
            Files.createDirectories(filePath.getParent());   // file-data 폴더가 없으면 만듭니다.
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public Channel save(Channel channel) {
        Map<UUID, Channel> data = load();
        data.put(channel.getId(), channel);
        write(data);
        return channel;
    }

    @Override
    public Optional<Channel> findById(UUID channelId) {
        Channel channel = load().get(channelId);
        return Optional.ofNullable(channel);
    }

    @Override
    public List<Channel> findAll() {
        return load().values().stream().toList();
    }

    @Override
    public boolean existsById(UUID channelId) {
        return load().containsKey(channelId);
    }

    @Override
    public void deleteById(UUID channelId) {
        Map<UUID, Channel> data = load();
        if (data.remove(channelId) == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다.");
        }
        write(data);
    }
}
