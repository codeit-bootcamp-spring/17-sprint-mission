package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.status.UserStatus;
import com.sprint.mission.discodeit.util.FileRepository;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.*;

@Repository
public class FileUserStatusRepository implements UserStatusRepository {
    private final FileRepository<UserStatus> repository;

    public FileUserStatusRepository(){
        this.repository = new FileRepository<UserStatus>(Path.of(System.getProperty("user.dir"), "data", "UserStatuses"));
    }

    @Override
    public UserStatus save(UserStatus readStatus){
        repository.save(readStatus.getId(), readStatus);

        return readStatus;
    }

    @Override
    public Optional<UserStatus> findById(UUID id){
        if (!repository.isExists(id))
            return Optional.empty();

        return Optional.ofNullable(repository.findById(id));
    }

    @Override
    public Optional<UserStatus> findByUserId(UUID userId){
        return repository.findAll().stream()
                .filter(s -> s.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public List<UserStatus> findAll(){
        return new ArrayList<>(repository.findAll());
    }

    @Override
    public void delete(UUID id){
        repository.delete(id);
    }

    @Override
    public void deleteByUserId(UUID userId){
        repository.findAll().stream()
                .filter(s -> s.getUserId().equals(userId))
                .map(UserStatus::getId)
                .toList()
                .forEach(repository::delete);
    }
}
