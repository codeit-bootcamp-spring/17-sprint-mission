package com.sprint.mission.discodeit.repository;


import com.sprint.mission.discodeit.entity.BinaryContent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BinaryContentRepository {
    BinaryContent save(BinaryContent binaryContent);
    Optional<BinaryContent> findById(UUID id);
    List<BinaryContent> findAll();
    boolean existsById(UUID id);
    void deleteById(UUID id);
    //ID 목록에 해당하는 BinaryContent 조회
    List<BinaryContent> findAllByIdIn(List<UUID> ids);
}
