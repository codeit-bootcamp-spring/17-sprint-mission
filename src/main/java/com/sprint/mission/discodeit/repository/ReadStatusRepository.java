package com.sprint.mission.discodeit.repository;


import com.sprint.mission.discodeit.entity.ReadStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReadStatusRepository {
    ReadStatus save(ReadStatus readStatus);

    List<ReadStatus> findAll();

    Optional<ReadStatus> findById(UUID id);

    List<ReadStatus> findByName(String name);

    void deleteById(UUID id);
}
