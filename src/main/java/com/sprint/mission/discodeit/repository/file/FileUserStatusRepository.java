package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.util.IOUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class FileUserStatusRepository implements UserStatusRepository {
    private final Path directory;

    public FileUserStatusRepository() {
        directory = Paths.get(System.getProperty("user.dir"), "data", "userStatus");
        IOUtils.init(directory);
    }

    @Override
    public UserStatus save(UserStatus userStatus) {
        IOUtils.save(IOUtils.getFilePath(directory, userStatus.getId()), userStatus);
        return userStatus;
    }

    @Override
    public List<UserStatus> findAll() {
        return IOUtils.load(directory, UserStatus.class);
    }

    @Override
    public Optional<UserStatus> findById(UUID id) {
        return Optional.ofNullable(IOUtils.loadOne(IOUtils.getFilePath(directory, id),UserStatus.class));
    }


    @Override
    public Optional<UserStatus> findByUserId(UUID userId) {
        return findAll().stream()
                .filter(x -> x.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public void deleteById(UUID id) {
        IOUtils.delete(IOUtils.getFilePath(directory,id));
    }

    @Override
    public void deleteAll(){
        IOUtils.deleteAll(directory);
    }
}
