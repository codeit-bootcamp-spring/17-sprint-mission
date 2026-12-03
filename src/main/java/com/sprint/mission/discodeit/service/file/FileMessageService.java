package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class FileMessageService implements MessageService {
    private final UserService userService; //authorId 를 알기 위함
    private final ChannelService channelService; // channelId 를 알기 위함

    private final Path filePath = Path.of("file-data", "messages.ser");

    public FileMessageService(UserService userService, ChannelService channelService) {
        this.userService = userService;
        this.channelService = channelService;
    }


    @SuppressWarnings("unchecked")
    private Map<UUID, Message> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in  = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (Map<UUID, Message>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("메시지를 읽지 못했습니다. : " + filePath, e);
        }
    }

    private void save(Map<UUID, Message> data) {
        try {
            Files.createDirectories(filePath.getParent());
            try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("메시지에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public Message create(String contents, UUID channelId, UUID authorId) {
        Channel channel = channelService.find(channelId);
        if (channel == null) {
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id: " + channelId);
        }
        User user = userService.find(authorId);
        if (user == null) {
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id: " + authorId);
        }


        Map<UUID, Message> data =load();
        Message message = new Message(contents, channelId, authorId);
        data.put(message.getId(), message);
        save(data);
        return message;
    }
    @Override
    public Message find(UUID id) {
        Message message =load().get(id);
        if (message == null) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id: " + id);
        }
        return message;
    }
    @Override
    public List<Message> findAll() {
        return new ArrayList<>(load().values());
    }
    @Override
    public Message update(UUID id, String content) {
        Map<UUID, Message> data = load();
        Message message = data.get(id);
        if (message == null) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id= " + id);
        }
        message.update(content);
        save(data);
        return message;
    }
    @Override
    public void delete(UUID id) {
        Map<UUID, Message> data = load();
        if (data.remove(id) == null) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id= " + id);
        }
        save(data);
    }

}
