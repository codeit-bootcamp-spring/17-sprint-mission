package com.sprint.mission.discodeit.service;
import com.sprint.mission.discodeit.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserService {
    //생성 c
    User create(String username, String email, String password);
    //단건 조회 r
    User find(UUID userId);
    //전체 조회 r
    List<User> findAll();
    //업데이트 u
    User update(UUID userId, String username, String email, String password);
    //삭제 d
    void delete(UUID userId);
}
