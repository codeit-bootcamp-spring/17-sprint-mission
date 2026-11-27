package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.util.FileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class FileUserRepository implements UserRepository {
    private final FileRepository<User> repository;

    public FileUserRepository() {
        this.repository = new FileRepository<User>(Paths.get(System.getProperty("user.dir"), "data", "users"));
    }


    public User save(User user){
        repository.save(user.getUserId(), user);

        return user;
    }

    public Optional<User> findById(UUID id){
        if (repository.isExists(id))
            return Optional.empty();

        return Optional.of(repository.findById(id));
    }

    public List<User> findAll(){
        return repository.findAll();
    }

    public void delete(UUID id){
        repository.delete(id);
    }

}
