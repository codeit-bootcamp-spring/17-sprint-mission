package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFUserRepository implements UserRepository {
    private final Map<UUID, User> data = new HashMap<>();
    private static JCFUserRepository instance;

    private JCFUserRepository() {
    }

    public static JCFUserRepository getInstance() {
        return (instance == null) ? instance = new JCFUserRepository() : instance;
    }

    @Override
    public User save(User entity) {
        Objects.requireNonNull(entity, "User는 null일 수 없음.");

        data.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public User findById(UUID id) {
        return data.get(id);
    }

    @Override
    public List<User> findAllById(List<UUID> ids) {
        return ids.stream()
                .map(data::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public boolean delete(UUID id) {
        return data.remove(id) != null;
    }

    @Override
    public Optional<User> findByUsername(String userName) {
        return findAll().stream().filter(user -> user.getName().equals(userName)).findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        return findAll().stream().anyMatch(user -> user.getName().equals(username));
    }

    @Override
    public boolean existsByEmail(String email) {
        return findAll().stream().anyMatch(user -> user.getEmail().equals(email));
    }
}
