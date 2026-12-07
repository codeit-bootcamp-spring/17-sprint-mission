package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Stream;

public class FileMessageService implements MessageService {
    private final Path directory;
    private final UserService userService;
    private final ChannelService channelService;

    public FileMessageService(UserService userService, ChannelService channelService) {
        this.userService = userService;
        this.channelService = channelService;
        this.directory = Paths.get(System.getProperty("user.dir"), "data", "message");
        init();
    }

    private void init() {
        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new UncheckedIOException("저장 폴더를 만들 수 없습니다: " + directory, e);
        }
    }

    private Path resolvePath(UUID id) {
        return directory.resolve(id + ".ser");
    }

    private void save(Message message) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(resolvePath(message.getId())))) {
            oos.writeObject(message);
        } catch (IOException e) {
            throw new UncheckedIOException("Message를 저장할 수 없습니다. id=" + message.getId(), e);
        }
    }

    private Message load(Path path) {
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            return (Message) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Message 파일을 읽을 수 없습니다: " + path, e);
        }
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        userService.find(authorId);
        channelService.find(channelId);

        Message message = new Message(content, channelId, authorId);
        save(message);
        return message;
    }

    @Override
    public Message find(UUID id) {
        Path path = resolvePath(id);
        if (Files.notExists(path)) {
            throw new NoSuchElementException("Message를 찾을 수 없습니다. id=" + id);
        }
        return load(path);
    }

    @Override
    public List<Message> findAll() {
        try (Stream<Path> paths = Files.list(directory)) {
            return paths
                    .filter(path -> path.toString().endsWith(".ser"))
                    .map(this::load)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Message 목록을 읽을 수 없습니다.", e);
        }
    }

    @Override
    public Message update(UUID id, String content) {
        Message message = find(id);
        message.update(content);
        save(message);
        return message;
    }

    @Override
    public void delete(UUID id) {
        try {
            if (!Files.deleteIfExists(resolvePath(id))) {
                throw new NoSuchElementException("Message를 찾을 수 없습니다. id=" + id);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Message를 삭제할 수 없습니다. id=" + id, e);
        }
    }
}
