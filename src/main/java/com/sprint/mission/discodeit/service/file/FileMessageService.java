package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class FileMessageService implements MessageService {
    private final Path filePath = Path.of("file-data", "messages.ser");
    private final UserService userService;
    private final ChannelService channelService;

    public FileMessageService(UserService userService, ChannelService channelService) {
        // this.data = new HashMap<>();
        this.userService = userService;
        this.channelService = channelService;
    }

    @SuppressWarnings("unchecked")
    private Map<UUID, Message> load() {
        if (!Files.exists(filePath)) {
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            return (Map<UUID, Message>) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("파일을 읽지 못했습니다.: " + filePath, e);
        }
    }

    private void save(Map<UUID, Message> data) {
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
    public Message create(UUID authorId, UUID channelId, String content) {
        userService.find(authorId);
        channelService.find(channelId);

        Map<UUID, Message> data = load();
        Message message = new Message(authorId, channelId, content);
        data.put(message.getId(), message);
        save(data);
        return message;
    }

    @Override
    public Message find(UUID id) {
        Message message = load().get(id);
        if (message == null) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + id);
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
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + id);
        }
        message.update(content);
        save(data);
        return message;
    }

    @Override
    public void delete(UUID id) {
        Map<UUID, Message> data = load();
        if (data.remove(id) == null) {
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + id);
        }
        save(data);
    }
}
