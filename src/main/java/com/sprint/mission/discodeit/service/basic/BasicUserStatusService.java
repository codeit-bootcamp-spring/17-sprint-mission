package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.UserStatusCreateRequest;
import com.sprint.mission.discodeit.dto.UserStatusDto;
import com.sprint.mission.discodeit.dto.UserStatusUpdateRequest;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserStatusService;
import com.sprint.mission.discodeit.status.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserStatusService implements UserStatusService {
    private final UserStatusRepository userStatusRepository;
    private final UserRepository userRepository;

    private void validateUserExists(UUID userId){
        userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다" + userId));
    }

    private void validateUsrStatusNotExists(UUID userId){
        if (userStatusRepository.findByUserId(userId).isPresent())
            throw new IllegalArgumentException("이미 유저 정보가 존재합니다." + userId);
    }

    private UserStatusDto toDto(UserStatus userStatus){
        return new UserStatusDto(userStatus.getId(), userStatus.getCreatedAt(), userStatus.getUpdatedAt(), userStatus.getUserId(),
                userStatus.getLastActiveAt(), userStatus.isOnline());
    }

    private UserStatus findUserStatus(UUID id) {
        return userStatusRepository.findByUserId(id)
                .orElseThrow(() -> new NoSuchElementException("유저 정보를 찾지 못했습니다." + id));
    }

    @Override
    public UserStatusDto create(UserStatusCreateRequest request){
        validateUserExists(request.userId());
        validateUsrStatusNotExists(request.userId());

        UserStatus userStatus = new UserStatus(request.userId(), request.lastActiveAt());

        userStatusRepository.save(userStatus);

        return toDto(userStatus);

    }

    @Override
    public UserStatusDto find(UUID id){
        return toDto(findUserStatus(id));
    }

    @Override
    public List<UserStatusDto> findAll(){
        return userStatusRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public UserStatusDto update(UUID id, UserStatusUpdateRequest request){

        UserStatus userStatus = findUserStatus(id);

        userStatus.update(request.newLastActiveAt());

        userStatusRepository.save(userStatus);

        return toDto(userStatus);
    }

    @Override
    public UserStatusDto updateByUserId(UUID userId, UserStatusUpdateRequest request){
        UserStatus userStatus = userStatusRepository.findByUserId(userId)
                .orElseThrow(() -> new NoSuchElementException("해당 유저의 정보를 찾지 못했습니다." + userId));

        userStatus.update(request.newLastActiveAt());

        userStatusRepository.save(userStatus);

        return toDto(userStatus);
    }

    @Override
    public void delete(UUID id){
        UserStatus userStatus = findUserStatus(id);

        userStatusRepository.delete(userStatus.getId());
    }
}
