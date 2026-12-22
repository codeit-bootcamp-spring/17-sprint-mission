package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.dto.LoginRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.entity.User;

public interface AuthService {
    //이 인터페이스는 인증 서비스 이다 로그인을 담당하는 Dto 쓰는지 안쓰는지 모르겠음
    UserDto login(LoginRequest request);
}
