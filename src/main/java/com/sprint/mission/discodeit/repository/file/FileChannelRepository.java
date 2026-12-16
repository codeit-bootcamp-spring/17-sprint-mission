package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class FileChannelRepository implements ChannelRepository {
    private final Path filePath = Path.of("file-data", "channels.ser");

    private Map<UUID, Channel> load() {
        if(!Files.exists(filePath)){
            return new HashMap<>();
        }

        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            if (!(in.readObject() instanceof Map<?, ?> rawMap)) {
                throw new IllegalStateException("잘못된 파일 형식입니다.");
            }
            return rawMap.entrySet().stream()
                    .filter(e -> e.getKey() instanceof UUID && e.getValue() instanceof Channel)
                    .collect(Collectors.toMap(e -> (UUID) e.getKey(), e -> (Channel) e.getValue()));

        } catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    private void write(Map<UUID, Channel> data){
        try{
            Files.createDirectories(filePath.getParent());
            try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))){
                out.writeObject(data);
            }
        } catch (IOException e){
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
    public Optional<Channel> findById(UUID id){
        return Optional.ofNullable(load().get(id));
    }

    @Override
    public List<Channel> findAll(){
        return new ArrayList<>(load().values());
    }

    @Override
    public boolean existsById(UUID id){
        return load().containsKey(id);
    }

    @Override
    public void deleteById(UUID id){
        Map<UUID, Channel> data = load();
        data.remove(id);
        write(data);
    }
}
