package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.ReadStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReadStatusRepository {
    ReadStatus save(ReadStatus readStatus);
    Optional<ReadStatus> findById(UUID id);
    List<ReadStatus> findAll();
    boolean existsById(UUID id);
    void deleteById(UUID id);

    List<ReadStatus> findAllByUserId(UUID userId);

    default List<ReadStatus> findAllByChannelId(UUID channelId) {
        return findAll().stream()
                .filter(status -> channelId != null && channelId.equals(status.getChannelId()))
                .toList();
    }
}