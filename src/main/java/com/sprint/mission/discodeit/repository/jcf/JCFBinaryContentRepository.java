package com.sprint.mission.discodeit.repository.jcf;


import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFBinaryContentRepository implements BinaryContentRepository {
// --- Fields ---
    private final Map<UUID, BinaryContent> data = new HashMap<>();

// --- BinaryContentRepository Implementation ---
    @Override
    public BinaryContent save(BinaryContent binaryContent) {
        ValidationUtils.requireNonNull(binaryContent, "binaryContent");

        data.put(binaryContent.getId(), binaryContent);
        return binaryContent;
    }

    @Override
    public Optional<BinaryContent> findById(UUID id) {
        ValidationUtils.requireNonNull(id, "id");

        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<BinaryContent> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public List<BinaryContent> findAllByIdIn(List<UUID> ids) {
        ValidationUtils.requireNonNull(ids, "ids");

        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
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