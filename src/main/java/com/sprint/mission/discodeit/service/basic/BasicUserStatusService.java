package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.service.UserStatusService;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserStatusService implements UserStatusService {
    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;
    @Override
    public UserStatus create(UserStatusCreateRequest request){
        if (!userRepository.existsById(request.userId())) {
            throw new NoSuchElementException("사용자가 존재 하지않습니다." + request.userId());
        }

        if(userStatusRepository.findByUserId(request.userId()).isPresent()){
            throw new IllegalArgumentException("이미 접속 기록이 존재합니다.");
        }
        return userStatusRepository.save(new UserStatus(request.userId(),request.lastActiveAt()));
    }
    @Override
    public UserStatus find(UUID userStatusId){
        return userStatusRepository.findById(userStatusId).orElseThrow(()-> new NoSuchElementException("접속 기록이 존재하지 않습니다."));
    }
    @Override
    public List<UserStatus> findAll(){
        return userStatusRepository.findAll();
    }
    @Override
    public UserStatus update(UUID userStatusId, UserStatusUpdateRequest request){
        UserStatus userStatus = find(userStatusId);
        userStatus.update(request.newLastActiveAt());
        return userStatusRepository.save(userStatus);

    }
    @Override
    public UserStatus updateByUserId(UUID userId,UserStatusUpdateRequest request){
        UserStatus userStatus = userStatusRepository.findByUserId(userId).orElseThrow(() ->  new NoSuchElementException("접속 기록이 존재하지 않습니다."));
        userStatus.update(request.newLastActiveAt());
        return userStatusRepository.save(userStatus);

    }
    @Override
    public void delete(UUID userStatusId){
        find(userStatusId);
        userStatusRepository.deleteById(userStatusId);
    }

}
