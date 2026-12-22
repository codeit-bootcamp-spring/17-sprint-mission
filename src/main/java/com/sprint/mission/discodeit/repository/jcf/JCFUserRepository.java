package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;

import java.util.*;
import java.util.stream.Collectors;

public class JCFUserRepository implements UserRepository {
    private final Map<UUID, User> data;

    public JCFUserRepository() {
        data = new HashMap<>();
    }

    @Override
    public User save(User user) {
        data.put(user.getId(),user);
        return user;
    }

    @Override
    public List<User> findAll() {
        return List.copyOf(data.values());
    }

    @Override
    public Optional<User> findById(UUID id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public Optional<User> findByName(String name) {
        return data.values().stream()
                .filter(x -> x.getName().equals(name))
                .findFirst();
    }

    @Override
    public void deleteById(UUID id) {
        data.remove(id);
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
        data.clear();
    }
}
