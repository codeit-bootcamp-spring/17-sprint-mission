package com.sprint.mission.discodeit.repository.jcf;


import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(prefix = "discodeit.repository", name = "type", havingValue = "jcf", matchIfMissing = true)
public class JCFBinaryContentRepository implements BinaryContentRepository {
    private final Map<UUID, BinaryContent> data = new HashMap<>();
    private static JCFBinaryContentRepository instance;

    private JCFBinaryContentRepository() {
    }

    public static JCFBinaryContentRepository getInstance() {
        return (instance == null) ? instance = new JCFBinaryContentRepository() : instance;
    }

    @Override
    public BinaryContent save(BinaryContent entity) {
        Objects.requireNonNull(entity, "BinaryContent는 null일 수 없음.");

        data.put(entity.getId(), entity);
        return entity;
    }

    @Override
    public Optional<BinaryContent> findById(UUID id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<BinaryContent> findAll() {
        return data.values().stream().toList();
    }

    @Override
    public List<BinaryContent> findAllByIdIn(List<UUID> ids) {
        return ids.stream()
                .map(this::findById)
                .flatMap(Optional::stream)
                .toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return data.containsKey(id);
    }

    @Override
    public void deleteById(UUID id) {
        data.remove(id);
    }
}