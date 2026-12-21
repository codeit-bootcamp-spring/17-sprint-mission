package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.service.util.IOUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class FileReadStatusRepository implements ReadStatusRepository {
    private final Path directory;

    public FileReadStatusRepository(){
        directory = Paths.get(System.getProperty("user.dir"),"data","readStatus");
        IOUtils.init(directory);

    }
    @Override
    public ReadStatus save(ReadStatus readStatus) {
        IOUtils.save(IOUtils.getFilePath(directory,readStatus.getId()),readStatus);
        return readStatus;
    }

    @Override
    public List<ReadStatus> findAll() {
        return IOUtils.load(directory, ReadStatus.class);
    }

    @Override
    public Optional<ReadStatus> findById(UUID id) {
        return Optional.ofNullable(IOUtils.loadOne(IOUtils.getFilePath(directory,id),ReadStatus.class));
    }

    @Override
    public List<ReadStatus> findAllByChannelId(UUID channelId) {
        return findAll().stream()
                .filter(x -> x.getChannelId().equals(channelId))
                .toList();
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        return findAll().stream()
                .filter(x -> x.getUserId().equals(userId))
                .toList();
    }

    @Override
    public Optional<ReadStatus> findByUserIdAndChannelId(UUID userId, UUID channelId) {
        return findAll().stream()
                .filter(x -> x.getUserId().equals(userId) && x.getChannelId().equals(channelId))
                .findFirst();
    }

    @Override
    public void deleteById(UUID id) {
        IOUtils.delete(IOUtils.getFilePath(directory,id));
    }

    @Override
    public void deleteByChannelId(UUID channelId) {
        findAllByChannelId(channelId).forEach(x -> deleteById(x.getId()));
    }

    @Override
    public void deleteAll(){
        IOUtils.deleteAll(directory);
    }
}
