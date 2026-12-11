package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "jcf")
public class JCFUserRepository implements UserRepository {
    private final Map<UUID, User> data;
    private final Set<String> names;
    private final Set<String> emails;

    public JCFUserRepository() {
        this.data = new HashMap<>();
        names = new HashSet<>();
        emails = new HashSet<>();
    }

    @Override
    public User save(User user) {
        data.put(user.getId(), user);
        names.add(user.getUserName());
        emails.add(user.getUserEmail());
        return user;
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
    public void delete(UUID userId) {
        data.remove(userId);
    }

    @Override
    public boolean existsByName(String name) {
        return names.contains(name);
    }

    @Override
    public boolean existsByEmail(String email) {
        return emails.contains(email);
    }

}
