package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.UserService;

import java.util.List;
import java.util.UUID;

public class BasicUserService implements UserService {

    UserRepository userRepository;

    public BasicUserService(UserRepository userRepository){
        this.userRepository = userRepository;
    }

    // CRUD
    @Override
    public User create(String userName, String email, String password) {
        User user = new User(userName, email, password);
        userRepository.save(user);

        return user;
    }

    @Override
    public User find(UUID userId) {
        User user = userRepository.findById(userId);
        try{
            if (user == null){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e){
            System.out.println("사용자 조회 실패: "+e);
            return null;
        }
        return user;
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public User update(UUID userId, String userName, String email, String password) {
        User user = find(userId);
        try{
            if (user == null){
                throw new IllegalArgumentException("사용자 조회 실패: " + userId);
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
        user.setUserName(userName);
        user.setEmail(email);
        user.setPassword(password);

        userRepository.save(user);
        return user;
    }

    @Override
    public void delete(UUID userId) {
        userRepository.deleteById(userId);
    }
}
