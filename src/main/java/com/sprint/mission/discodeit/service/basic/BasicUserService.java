package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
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

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicUserService implements UserService {

    private final UserRepository userRepository;
    private final UserStatusRepository userStatusRepository;
    private final BinaryContentRepository binaryContentRepository;

    @Override
    public UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile) {
        //필수 입력값 검증
        validateUserFields(
                request.username(),
                request.email(),
                request.password()
        );

        //1. 중복 확인을 저장보다 먼저
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("이미 있는 username입니다: " + request.username());
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("이미 있는 email입니다: " + request.email());
        }
        //2.프로필 이미지가 있으면 BinaryContent로 저장하고 id를 받기
        UUID profileId = null;
        if (profile.isPresent()) {
            BinaryContentCreateRequest p = profile.get();
            profileId = binaryContentRepository.save(new BinaryContent(p.fileName(), p.contentType(), p.bytes())).getId();
        }
        //3.User 저장
        User user = userRepository.save(new User(request.username(), request.email(), request.password(), profileId));
        //4.방금 가입했으니 마지막 접속 시간은 지금
        userStatusRepository.save(new UserStatus(user.getId(), Instant.now()));
        return toDto(user);
    }

    @Override
    public UserDto find(UUID userId) {
        return toDto(findUser(userId));
    }

    @Override
    public List<UserDto> findAll() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public UserDto update(UUID userId, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile) {
        //1. 사용자 조회
        User user = findUser(userId);

        //2. 변경 요청이 없는 항목은 기존 값 유지
        String username = request.username() != null
                ? request.username()
                : user.getUsername();

        String email = request.email() != null
                ? request.email()
                : user.getEmail();

        String password = request.password() != null
                ? request.password()
                : user.getPassword();


        //필수 입력값 검증
        validateUserFields(username, email, password);
        //3. username, email 중복 확인
        if (!user.getUsername().equals(username)
                && userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("이미 있는 username입니다: " + username);
        }
        if (!user.getEmail().equals(email)
                && userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("이미 있는 email입니다: " + email);
        }
        //4. 새 프로필 이미지 저장 및 기존 프로필 삭제
        UUID profileId = user.getProfileId();

        if (profile.isPresent()) {
            BinaryContentCreateRequest p = profile.get();

            UUID newProfileId = binaryContentRepository.save(
                    new BinaryContent(p.fileName(), p.contentType(), p.bytes())
            ).getId();

            if (profileId != null) {
                binaryContentRepository.deleteById(profileId);
            }
            profileId = newProfileId;
        }
        //5. User 수정 후 다시 저장
        user.update(username, email, password, profileId);
        userRepository.save(user);

        return  toDto(user);
    }

    @Override
    public void delete(UUID userId) {
        //1.사용자 조회
        User user = findUser(userId);

        //2. 프로필 이미자가 있으면 삭제
        if (user.getProfileId() != null) {
            binaryContentRepository.deleteById(user.getProfileId());
        }

        //3. 사용자의 UserStatus 삭제
        userStatusRepository.deleteByUserId(userId);
        //4. 사용자 삭제
        userRepository.deleteById(userId);
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다. id= " + userId));
    }

    //User를 응답 DTO로 바꿉니다. find와 findAll이 같이 써서 결과가 어긋나지 않습니다.
    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findByUserId(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(),
                user.getUsername(), user.getEmail(), user.getProfileId(), online);
    }
    private void validateUserFields(
            String username,
            String email,
            String password
    ) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("사용자 이름은 필수입니다.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("이메일은 필수입니다.");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("비밀번호는 필수입니다.");
        }
    }
}

