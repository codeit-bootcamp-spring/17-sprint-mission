package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.service.util.IOUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class FileChannelRepository implements ChannelRepository {
    private final Path directory;

    public FileChannelRepository() {
        directory = Paths.get(System.getProperty("user.dir"),"data","channels");
        IOUtils.init(directory);
    }

    @Override
    public Channel save(Channel channel) {
        IOUtils.save(IOUtils.getFilePath(directory,channel.getId()),channel);
        return channel;
    }

    @Override
    public List<Channel> findAll() {
        return IOUtils.load(directory, Channel.class);
    }

    @Override
    public Optional<Channel> findById(UUID id) {
        return Optional.ofNullable(IOUtils.loadOne(IOUtils.getFilePath(directory,id),Channel.class));
    }

    @Override
    public List<Channel> findByName(String name) {
        return findAll().stream()
                .filter(x -> x.getName().equals(name))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteById(UUID id) {
        IOUtils.delete(IOUtils.getFilePath(directory,id));
    }

    @Override
    public boolean existsId(UUID id) {
        return findAll().stream().anyMatch(x -> x.getId().equals(id));
    }

    @Override
    public void deleteAll(){
        IOUtils.deleteAll(directory);
    }
}
