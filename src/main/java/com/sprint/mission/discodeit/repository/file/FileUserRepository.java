package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.util.IOUtils;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class FileUserRepository implements UserRepository {
    private final Path directory;

    public FileUserRepository() {
        directory = Paths.get(System.getProperty("user.dir"), "data", "users");
        IOUtils.init(directory);
    }


    @Override
    public User save(User user) {
        IOUtils.save(IOUtils.getFilePath(directory, user.getId()), user);
        return user;
    }

    @Override
    public List<User> findAll() {
        return IOUtils.load(directory,User.class);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(IOUtils.loadOne(IOUtils.getFilePath(directory, id),User.class));
    }

    @Override
    public Optional<User> findByName(String name) {
        return findAll().stream()
                .filter(x -> x.getName().equals(name))
                .findFirst();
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
    public boolean existsName(String name) {
        return findAll().stream().anyMatch(x -> x.getName().equals(name));
    }

    @Override
    public boolean existsEmail(String email) {
        return findAll().stream().anyMatch(x -> x.getEmail().equals(email));
    }

    @Override
    public void deleteAll(){
        IOUtils.deleteAll(directory);
    }
}
