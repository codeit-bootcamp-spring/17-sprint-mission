package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FileMessageService implements MessageService {
    private final Path filePath = Path.of("file-data", "messages.ser");
    private final UserService userService;
    private final ChannelService channelService;

    public FileMessageService(UserService userService, ChannelService channelService) {
        this.userService = userService;
        this.channelService = channelService;
    }

    @SuppressWarnings("unchecked")
    private Map<UUID, Message> load() {
        if(!Files.exists(filePath)){
            return new HashMap<>();
        }
        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            return (Map<UUID, Message>) in.readObject();
        } catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("메시지를 읽지 못했습니다: " + filePath, e);
        }
    }

    private void save(Map<UUID, Message> data){
        try{
            Files.createDirectories(filePath.getParent());
            try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))){
                out.writeObject(data);
            }
        } catch (IOException e){
            throw new RuntimeException("메시지를 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public Message create(UUID channelId, UUID authorId, String content) {
        channelService.find(channelId);
        userService.find(authorId);

        Map<UUID, Message> data = load();
        Message message = new Message(channelId, authorId, content);
        data.put(message.getId(), message);
        save(data);
        return message;
    }

    @Override
    public Message find(UUID messageId){
        Message message = load().get(messageId);
        if(message == null){
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + messageId);
        }
        return message;
    }

    @Override
    public List<Message> findAll(){
        return new ArrayList<>(load().values());
    }

    @Override
    public Message update(UUID messageId, String content){
        Map<UUID, Message> data = load();
        Message message = data.get(messageId);
        if(message == null){
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + messageId);
        }
        message.update(content);
        save(data);
        return message;
    }

    @Override
    public void delete(UUID channelId){
        Map<UUID, Message> data = load();
        if(data.remove(channelId) == null){
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + channelId);
        }
        save(data);
    }
}