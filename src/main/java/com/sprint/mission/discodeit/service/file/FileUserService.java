package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.file.FileUserRepository;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.util.FileIoHelper;
import com.sprint.mission.discodeit.util.FileRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/*
public class FileUserService implements UserService {
    private final UserRepository userRepository;

    public FileUserService(UserRepository userRepository) {
        */
/*this.directory = Paths.get(System.getProperty("user.dir"), "data", "users");
        FileIoHelper.init(directory);*//*

        this.userRepository = userRepository;

    }

   */
/* private Path getFilePath(UUID userId)
    {
        return directory.resolve(userId + ".ser");
    }*//*


    @Override
    public User create(UserCreateRequest request, BinaryContentCreateRequest binaryRequest){
        return create(request, null);
    }

    @Override
    public User create(UserCreateRequest request) {
        User user = new User(request.name(), request.email(), request.password(), null);

        userRepository.save(user);

        return user;
    }

    @Override
    public User findById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("사용자를 찾을 수 없습니다" + userId));
    }

    @Override
    public List<User> findByAll() {
        return userRepository.findAll();
    }

    @Override
    public User update(UUID userId, String userName) {
        User user = findById(userId);

        user.update(userName);

        userRepository.save(user);

        return user;
    }

    @Override
    public void delete(UUID userId) {
        findById(userId);

        userRepository.delete(userId);
    }

}
*/
