package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.jcf.JCFUserRepository;
import com.sprint.mission.discodeit.service.UserService;

import java.util.*;

public class JCFUserService implements UserService {

    JCFUserRepository jcfUserRepository;

    public JCFUserService(JCFUserRepository jcfUserRepository){
        this.jcfUserRepository = jcfUserRepository;
    }


    @Override
    public User create(String userName, String email, String password) {

        User user = new User(userName, email, password);
        jcfUserRepository.save(user);

        return user;
    }

    @Override
    public User find(UUID userId) {

        if (!jcfUserRepository.existsById(userId)) {
            System.out.println("사용자 조회 실패: id=" + userId);
            return null;
        }
        User user = jcfUserRepository.findById(userId);

        return user;
    }

    @Override
    public List<User> findAll() {
        return jcfUserRepository.findAll();
    }


    @Override
    public User update(UUID userId, String userName, String email, String password) {

        if (!jcfUserRepository.existsById(userId)){
            System.out.println("사용자 수정 실패: id=" + userId);
            return null;
        }
        User user = find(userId);
        user.setUserName(userName);
        user.setEmail(email);
        user.setPassword(password);
        user = jcfUserRepository.save(user);

        return user;
    }

    @Override
    public void delete(UUID userId) {

        if (!jcfUserRepository.existsById(userId)){
            System.out.println("사용자 삭제 실패: id=" + userId);
            return;
        }
        jcfUserRepository.deleteById(userId);
    }
}
