package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.UserStatusRepository;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.status.UserStatus;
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
    private final ReadStatusRepository readStatusRepository;


    private void validateName(String name){
        if (userRepository.existsByName(name))
            throw new RuntimeException("이미 존재하는 아이디 입니다: " + name);
    }

    private void validateEmail(String email){
        if (userRepository.existsByEmail(email))
            throw new RuntimeException("이미 존재하는 이메일 입니다: " + email);
    }

    private UserDto toDto(User user) {
        boolean online = userStatusRepository.findById(user.getId())
                .map(UserStatus::isOnline)
                .orElse(false);
        return new UserDto(user.getId(), user.getCreatedAt(), user.getUpdatedAt(),
                user.getUserName(), user.getUserEmail(), user.getProfileId(), online);
    }

    private User findUser(UUID userId){
        return userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다" + userId));
    }


    @Override
    public UserDto create(UserCreateRequest request){

        return create(request, null);
    }

    @Override
    public UserDto create(UserCreateRequest request, Optional<BinaryContentCreateRequest> profile) {

        validateName(request.name());
        validateEmail(request.email());

      UUID profileId = profile
              .map(p -> {
                  BinaryContent binaryContent = new BinaryContent(
                          p.filename(),
                          p.contentType(),
                          p.bytes()
                  );
                  return binaryContentRepository.save(binaryContent).getId();
              })
              .orElse(null);

        User user = new User(
                request.name(),
                request.email(),
                request.password(),
                profileId
        );

        userRepository.save(user);

        userStatusRepository.save(new UserStatus(user.getId(), Instant.now()));

        return toDto(user);

    }

    @Override
    public UserDto find(UUID userId) {
        return toDto(findUser(userId));
    }

    @Override
    public List<UserDto> findByAll() {
        return userRepository.findAll().stream()
                .map(this::toDto)
                .toList();

    }

    @Override
    public UserDto update(UUID userId, UserUpdateRequest request, Optional<BinaryContentCreateRequest> profile) {
        User user = findUser(userId);

        if (!request.name().equals(user.getUserName()))
            validateName(request.name());

        if (!request.email().equals(user.getUserEmail()))
            validateEmail(request.email());


        UUID newProfileId = profile
                .map(p -> {
                    if (user.getProfileId() != null) {
                        binaryContentRepository.delete(user.getProfileId());
                    }

                    BinaryContent binaryContent = new BinaryContent(
                            p.filename(),
                            p.contentType(),
                            p.bytes()
                    );

                    return binaryContentRepository.save(binaryContent).getId();

                })
                .orElse(user.getProfileId());

        user.update(request.name(), request.email(), newProfileId);

        userRepository.save(user);

        return toDto(user);

    }

    @Override
    public void delete(UUID userId) {
        User user = findUser(userId);

        if (user.getProfileId() != null)
            binaryContentRepository.delete(user.getProfileId());

        userStatusRepository.deleteByUserId(userId);

        userRepository.delete(userId);

    }

}
