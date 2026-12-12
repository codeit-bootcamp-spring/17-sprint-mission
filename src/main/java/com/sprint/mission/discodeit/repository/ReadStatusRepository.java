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

    List<ReadStatus> findAllByChannelId(UUID channelId);
    void deleteAllByChannelId(UUID channelId);

    //사용자별 조회
    List<ReadStatus> findAllByUserId(UUID userId);
}
