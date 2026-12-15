package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.UserStatus;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BasicUserService implements UserService {
    private final UserRepository userRepository;
    private final BinaryContentRepository binaryContentRepository;
    private final UserStatusRepository userStatusRepository;

    @Override
    public UserDto create(UserCreateRequest req, BinaryContentRequest profile) {
        if(userRepository.existsName(req.username()))
            throw new IllegalArgumentException("사용 중인 이름입니다: " + req.username());
        if(userRepository.existsEmail(req.email()))
            throw new IllegalArgumentException("사용 중인 이메일입니다: " + req.email());

        UUID profileId = null;
        if(profile != null){
            BinaryContent content = binaryContentRepository.save(new BinaryContent(profile.fileName(), profile.contentType(), profile.bytes()));
            profileId = content.getId();
        }
        User user = userRepository.save(new User(req.username(), req.email(), req.password(), profileId));
        UserStatus status = userStatusRepository.save(new UserStatus(user.getId()));

        return UserDto.of(user,status);
    }

    @Override
    public UserDto find(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("유저를 찾을 수 없습니다: "+id));
        UserStatus status = userStatusRepository.findByUserId(user.getId()).orElseThrow(() -> new NoSuchElementException("유저 상태를 찾을 수 없습니다: " + user.getId()));


        return UserDto.of(user,status);
    }

    @Override
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(x -> {
                    UserStatus status = userStatusRepository.findByUserId(x.getId()).orElseThrow(() -> new NoSuchElementException("유저 상태를 찾을 수 없습니다: " + x.getId()));
                    return UserDto.of(x, status);
                })
                .toList();
    }

    @Override
    public UserDto findByName(String name) {
        User user = userRepository.findByName(name).orElseThrow(() -> new NoSuchElementException("유저를 찾을 수 없습니다: "+name));
        UserStatus status = userStatusRepository.findByUserId(user.getId()).orElseThrow(() -> new NoSuchElementException("유저 상태를 찾을 수 없습니다: " + user.getId()));
        return UserDto.of(user,status);
    }

    @Override
    public void update(UserUpdateRequest req, BinaryContentRequest profile) {
        User user = userRepository.findById(req.id()).orElseThrow(() -> new NoSuchElementException("유저를 찾을 수 없습니다: "+ req.id()));

        if(req.username() != null && !req.username().isBlank() && !user.getName().equals(req.username())) {
            if(userRepository.existsName(req.username())) throw new IllegalArgumentException("이미 존재하는 이름입니다: "+req.username());
            user.updateName(req.username());
        }
        if(req.email() != null && !req.email().isBlank() && !user.getEmail().equals(req.email())) {
            if(userRepository.existsEmail(req.email())) throw new IllegalArgumentException("이미 존재하는 메일입니다: "+req.email());
            user.updateEmail(req.email());
        }
        if(req.password() != null && !req.password().isBlank()) user.updatePassword(req.password());
        if(profile != null){
            if(user.getProfileId() != null){
                binaryContentRepository.deleteById(user.getProfileId());
            }
            BinaryContent content = binaryContentRepository.save(new BinaryContent(profile.fileName(), profile.contentType(), profile.bytes()));
            user.updateProfile(content.getId());
        }
        userRepository.save(user);
    }

    @Override
    public void delete(UUID id) {
        User user = userRepository.findById(id).orElseThrow(() -> new NoSuchElementException("유저를 찾을 수 없습니다: " + id));
        userStatusRepository.findByUserId(id).ifPresent(x -> userStatusRepository.deleteById(x.getId()));
        if (user.getProfileId() != null) binaryContentRepository.deleteById(user.getProfileId());
        userRepository.deleteById(id);
    }
}
