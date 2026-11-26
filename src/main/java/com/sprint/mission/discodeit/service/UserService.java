package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.User;

import java.util.List;
import java.util.UUID;


public interface UserService {
    User create(String username, String email, String password); //생성
    User find(UUID userId);
    List<User> findAll();
    User update (UUID userId, String username, String email, String password);
    //여기서 userId 는 수정 할수 없고 유저를 찾기위한 대상 이다 바뀌지 않는다.
    void delete(UUID userId);
}
