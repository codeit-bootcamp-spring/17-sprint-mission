package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.ReadStatusCreateRequest;
import com.sprint.mission.discodeit.dto.ReadStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.ReadStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReadStatusService {

    public ReadStatus create(ReadStatusCreateRequest request);
    public ReadStatus find(UUID id);
    public List<ReadStatus> findAllByUserId(UUID userId);
    public ReadStatus update(UUID id, ReadStatusUpdateRequest request);
    public void delete(UUID id);
}
