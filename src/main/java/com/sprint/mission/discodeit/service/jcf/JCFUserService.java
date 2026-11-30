package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.jcf.JCFUserRepository;
import com.sprint.mission.discodeit.service.UserService;

import java.util.*;

public class JCFUserService implements UserService {

    JCFUserRepository jcfUserRepository;

    @Override
    public User create(String userName, String email, String password) {

        User user = new User(userName, email, password);
        jcfUserRepository.data.put(user.getId(), user);

        return user;
    }

    @Override
    public User find(UUID userId) {

        User user = jcfUserRepository.data.get(userId);
        try{
            if (user == null){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("사용자 조회 실패: id=" + userId);
        }
        return user;
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(jcfUserRepository.data.values());
    }


    @Override
    public User update(UUID userId, String userName, String email, String password) {

        User user = find(userId);
        try{
            if (user == null)
                throw new IllegalArgumentException();
            user.update(userName, email, password);
        } catch (IllegalArgumentException e){
            System.out.println("사용자 수정 실패: id=" + userId);
        }
        return user;
    }

    @Override
    public void delete(UUID userId) {

        User user = jcfUserRepository.data.get(userId);
        try{
            if (!jcfUserRepository.data.containsKey(userId)){
                throw new IllegalArgumentException();
            }
        }
        catch (IllegalArgumentException e){
            System.out.println("사용자 삭제 실패: id=" + userId);
        }
        jcfUserRepository.data.remove(userId);
    }
}
