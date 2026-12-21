package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFReadStatusRepository implements ReadStatusRepository {
// --- Fields ---
    private final Map<UUID, ReadStatus> data = new HashMap<>();

// --- ReadStatusRepository Implementation ---
    @Override
    public ReadStatus save(ReadStatus readStatus) {
        ValidationUtils.requireNonNull(readStatus, "readStatus");

        data.put(readStatus.getId(), readStatus);
        return readStatus;
    }

    @Override
    public Optional<ReadStatus> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<ReadStatus> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId) {
        ValidationUtils.requireNonNull(userId, "userId");

        return findAll().stream()
                .filter(entity -> userId.equals(entity.getUserId()))
                .toList();
    }

    @Override
    public List<ReadStatus> findAllByChannelId(UUID channelId) {
        ValidationUtils.requireNonNull(channelId, "channelId");

        return findAll().stream()
                .filter(entity -> channelId.equals(entity.getChannelId()))
                .toList();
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