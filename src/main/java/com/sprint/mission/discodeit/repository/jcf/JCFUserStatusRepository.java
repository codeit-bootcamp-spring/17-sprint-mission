package com.sprint.mission.discodeit.repository.jcf;

import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.status.UserStatus;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "jcf")
public class JCFUserStatusRepository implements UserStatusRepository {
    private final Map<UUID, UserStatus> data;

    public JCFUserStatusRepository(){
        this.data = new HashMap<>();
    }

    @Override
    public UserStatus save(UserStatus readStatus){
        data.put(readStatus.getId(), readStatus);

        return readStatus;
    }

    @Override
    public Optional<UserStatus> findById(UUID id){
        UserStatus userStatus = data.get(id);

        return Optional.ofNullable(userStatus);
    }

    @Override
    public Optional<UserStatus> findByUserId(UUID userId){
        return data.values().stream()
                .filter(s -> s.getUserId().equals(userId))
                .findFirst();
    }

    @Override
    public List<UserStatus> findAll(){
        return new ArrayList<>(data.values());
    }

    @Override
    public void delete(UUID id){
        data.remove(id);
    }

    @Override
    public void deleteByUserId(UUID userId){
        data.values().removeIf(s -> s.getUserId().equals(userId));
    }
}
