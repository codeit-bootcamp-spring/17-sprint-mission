package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFUserRepository implements UserRepository {
// --- Fields ---
    private final Map<UUID, User> data = new HashMap<>();
// --- UserRepository Implementation ---
    @Override
    public User save(User user) {
        ValidationUtils.requireNonNull(user, "user");

        data.put(user.getId(), user);
        return user;
    }

    @Override
    public Optional<User> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<User> findAllById(List<UUID> ids) {
        ValidationUtils.requireNonNull(ids, "ids");

        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public List<User> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        ValidationUtils.requireNonBlank(username, "username");

        return findAll().stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public boolean existsByUsername(String username) {
        ValidationUtils.requireNonBlank(username, "username");

        return findAll().stream().anyMatch(user -> user.getUsername().equals(username));
    }

    @Override
    public boolean existsByEmail(String email) {
        ValidationUtils.requireNonBlank(email, "email");

        return findAll().stream()
                .anyMatch(user -> user.getEmail().equals(email));
    }

    @Override
    public void deleteById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        data.remove(id);
    }
}
