package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.service.ChannelService;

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

public class FileChannelService implements ChannelService {
    private final Path directory;

    public FileChannelService() {
        this.directory = Paths.get(System.getProperty("user.dir"), "data", "channel");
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

    private void save(Channel channel) {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                Files.newOutputStream(resolvePath(channel.getId()))
        )){
            oos.writeObject(channel);
        } catch (IOException e) {
            throw new UncheckedIOException("Channel을 저장할 수 없습니다. id=" + channel.getId(), e);
        }
    }

    private Channel load(Path path) {
        try (ObjectInputStream ois = new ObjectInputStream(
                Files.newInputStream(path)
        )) {
            return (Channel) ois.readObject();
        }  catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Channel 파일을 읽을 수 없습니다: " + path, e);
        }
    }

    @Override
    public Channel create(ChannelType type, String name, String description) {
        Channel channel = new Channel(type, name, description);
        save(channel);
        return channel;
    }

    @Override
    public Channel find(UUID id) {
        Path path = resolvePath(id);
        if (Files.notExists(path)) {
            throw new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + id);
        }
        return load(path);
    }

    @Override
    public List<Channel> findAll() {
        try (Stream<Path> paths = Files.list(directory)) {
            return paths
                    .filter(path -> path.toString().endsWith(".ser"))
                    .map(this::load)
                    .toList();
        }catch (IOException e) {
            throw new UncheckedIOException("Channel 목록을 읽을 수 없습니다.", e);
        }
    }

    @Override
    public Channel update(UUID id, String name, String description) {
        Channel channel = find(id);
        channel.update(name, description);
        save(channel);
        return channel;
    }

    @Override
    public void delete(UUID id) {
        try {
            if (!Files.deleteIfExists(resolvePath(id))) {
                throw new NoSuchElementException("Channel을 찾을 수 없습니다. id=" + id);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Channel을 삭제할 수 없습니다. id=" + id, e);
        }
    }
}
