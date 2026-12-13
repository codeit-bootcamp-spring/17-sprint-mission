package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "jcf", matchIfMissing = true)
@Repository
public class JCFUserRepository implements UserRepository {

    private final Map<UUID, User> data = new HashMap<>();

    @Override
    public User save(User user) {
        data.put(user.getId(), user);
        return user;
    }

    @Override
    public boolean existsById(UUID userId) {
        return data.containsKey(userId);
    }

    @Override
    public Optional<User> findById(UUID userId) {
        return Optional.ofNullable(data.get(userId));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(data.values());
    }

    @Override
    public User deleteById(UUID userId) {
        return data.remove(userId);
    }

    @Override
    public Optional<User> findByUserName(String userName) {
        return findAll().stream()
                .filter(user -> user.getUserName().equals(userName))
                .findFirst();
    }

    @Override
    public boolean existsByUserName(String userName) {
        return findAll().stream().anyMatch(
                user -> user.getUserName().equals(userName)
        );
    }

    @Override
    public Optional<User> findByUserEmail(String email) {
        return findAll().stream()
                .filter(user -> user.getEmail().equals(email))
                .findFirst();
    }


    @Override
    public boolean existsByEmail(String email) {
        return findAll().stream().anyMatch(
                user -> user.getEmail().equals(email)
        );
    }
}
