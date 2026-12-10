package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class BasicUserService implements UserService {
    private final UserRepository repo;

    @Override
    public User create(String name, String email, String nickname, UUID profileId) {
        return repo.save(new User(name, email, nickname, profileId));
    }

    @Override
    public User read(UUID id) {
        return repo.findById(id).orElseThrow(() -> new NoSuchElementException("유저를 찾을 수 없습니다: "+id));
    }

    @Override
    public List<User> readAll() {
        return repo.findAll();
    }

    @Override
    public void update(UUID id, String name) {
        User user = read(id);

        user.updateName(name);
        repo.save(user);
    }

    @Override
    public void delete(UUID id) {
        if(repo.findById(id).isEmpty()){
            throw new NoSuchElementException("유저를 찾을 수 없습니다: " + id);
        }
        repo.deleteById(id);
    }

    @Override
    public List<User> findByName(String name) {
        return repo.findByName(name);
    }
}
