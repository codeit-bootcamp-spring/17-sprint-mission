package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.status.ReadStatus;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;


@Repository
@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "jcf")
public class JCFReadStatusRepository implements ReadStatusRepository {
    private final Map<UUID, ReadStatus> data;

    public JCFReadStatusRepository(){
        this.data = new HashMap<>();
    }

    @Override
    public ReadStatus save(ReadStatus readStatus){
        data.put(readStatus.getId(), readStatus);

        return readStatus;

    }

    @Override
    public Optional<ReadStatus> findById(UUID id){
        ReadStatus readStatus =  data.get(id);

        return Optional.ofNullable(readStatus);
    }

    @Override
    public List<ReadStatus> findAllByUserId(UUID userId){
        return data.values().stream()
                .filter(r -> r.getUserId().equals(userId))
                .toList();
    }

    @Override
    public List<ReadStatus> findAllByChannelId(UUID channelId){
        return data.values().stream()
                .filter(r -> r.getChannelId().equals(channelId))
                .toList();
    }

    @Override
    public void delete(UUID id){
        data.remove(id);
    }
}
