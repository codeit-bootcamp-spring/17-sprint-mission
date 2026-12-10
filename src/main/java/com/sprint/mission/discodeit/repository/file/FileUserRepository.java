package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.util.FileRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class FileUserRepository implements UserRepository {
    private final FileRepository<User> repository;

    public FileUserRepository() {
        this.repository = new FileRepository<User>(Path.of(System.getProperty("user.dir"), "data", "users"));
    }


    public User save(User user) {
        repository.save(user.getId(), user);

        return user;
    }

    public Optional<User> findById(UUID userId) {
        if (!repository.isExists(userId))
            return Optional.empty();

        return Optional.of(repository.findById(userId));
    }

    public List<User> findAll() {
        return repository.findAll();
    }

    public void delete(UUID userId) {
        repository.delete(userId);
    }

    @Override
    public boolean existsByName(String name) {
        return repository.findAll().stream()
                .anyMatch(s -> s.getUserName().equals(name));
    }

    @Override
    public boolean existsByEmail(String email) {
        return repository.findAll().stream()
                .anyMatch(s -> s.getUserEmail().equals(email));
    }

}
