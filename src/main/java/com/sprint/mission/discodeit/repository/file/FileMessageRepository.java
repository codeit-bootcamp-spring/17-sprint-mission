package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class FileMessageRepository implements MessageRepository {
    private final Path filePath = Path.of("file-data", "messages.ser");

    private Map<UUID, Message> load() {
        if(!Files.exists(filePath)){
            return new HashMap<>();
        }

        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            if (!(in.readObject() instanceof Map<?, ?> rawMap)) {
                throw new IllegalStateException("잘못된 파일 형식입니다.");
            }
            return rawMap.entrySet().stream()
                    .filter(e -> e.getKey() instanceof UUID && e.getValue() instanceof Message)
                    .collect(Collectors.toMap(e -> (UUID) e.getKey(), e -> (Message) e.getValue()));

        } catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    private void write(Map<UUID, Message> data){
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
    public Message save(Message message) {
        Map<UUID, Message> data = load();
        data.put(message.getId(), message);
        write(data);
        return message;
    }

    @Override
    public Optional<Message> findById(UUID id){
        return Optional.ofNullable(load().get(id));
    }

    @Override
    public List<Message> findAll(){
        return new ArrayList<>(load().values());
    }

    @Override
    public boolean existsById(UUID id){
        return load().containsKey(id);
    }

    @Override
    public void deleteById(UUID id){
        Map<UUID, Message> data = load();
        data.remove(id);
        write(data);
    }

    @Override
    public List<Message> findAllByChannelId(UUID channelId) {
        return load().values().stream()
                .filter(message -> message.getChannelId().equals(channelId))
                .toList();
    }
}
