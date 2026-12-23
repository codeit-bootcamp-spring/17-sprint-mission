package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFUserStatusRepository implements UserStatusRepository {
// --- Fields ---
    private final Map<UUID, UserStatus> data = new HashMap<>();

// --- UserStatusRepository Implementation ---
    @Override
    public UserStatus save(UserStatus userStatus) {
        ValidationUtils.requireNonNull(userStatus, "userStatus");

        data.put(userStatus.getId(), userStatus);
        return userStatus;
    }

    @Override
    public Optional<UserStatus> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        UserStatus userStatus = data.get(id);
        return Optional.ofNullable(userStatus);
    }

    @Override
    public Optional<UserStatus> findByUserId(UUID userId) {
        ValidationUtils.requireNonNull(userId, "userId");

        return findAll().stream()
                .filter(entity -> userId.equals(entity.getUserId()))
                .findFirst();
    }

    @Override
    public List<UserStatus> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public boolean existsById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return data.containsKey(id);
    }

    @Override
    public void deleteById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        data.remove(id);
    }
}