package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.status.ReadStatus;
import com.sprint.mission.discodeit.util.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "file")
public class FileReadStatusRepository implements ReadStatusRepository {
    private final FileRepository<ReadStatus> repository;

    public FileReadStatusRepository(
            @Value("${discodeit.repository.file-directory:data}") String rootDir
    ){
        this.repository = new FileRepository<ReadStatus>(Path.of(System.getProperty("user.dir"), rootDir, "ReadStatuses"));
    }

    @Override
    public ReadStatus save(ReadStatus readStatus){
        repository.save(readStatus.getId(), readStatus);

        return readStatus;

    }

    @Override
    public Optional<ReadStatus> findById(UUID id){
        if (!repository.isExists(id))
            return Optional.empty();

        return Optional.ofNullable(repository.findById(id));
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId){
        return repository.findAll().stream()
                .filter(r -> r.getUserId().equals(userId))
                .toList();
    }

    @Override
    public List<ReadStatus> findAllByChannelId(UUID channelId){
        return repository.findAll().stream()
                .filter(r -> r.getChannelId().equals(channelId))
                .toList();
    }

    @Override
    public void delete(UUID id){
        repository.delete(id);
    }
}
