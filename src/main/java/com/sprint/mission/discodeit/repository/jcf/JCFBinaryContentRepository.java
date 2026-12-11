package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import org.springframework.stereotype.Repository;

import java.util.*;


public class JCFBinaryContentRepository implements BinaryContentRepository {
    private final Map<UUID, BinaryContent> data;

    public JCFBinaryContentRepository(){
        this.data = new HashMap<>();
    }

    @Override
    public BinaryContent save(BinaryContent binaryContent){
        data.put(binaryContent.getId(), binaryContent);

        return binaryContent;
    }

    @Override
    public Optional<BinaryContent> findById(UUID id){
        BinaryContent binaryContent = data.get(id);

        return Optional.ofNullable(binaryContent);
    }

    @Override
    public List<BinaryContent> findAll(){
        return new ArrayList<>(data.values());
    }

    @Override
    public void delete(UUID id){
        data.remove(id);
    }
}
