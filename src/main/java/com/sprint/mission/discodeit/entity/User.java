package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

import java.io.Serializable;
@Getter
public class User implements Serializable{
    private static final long serialVersionUID = 1L;

    // 공통 필드
    private final UUID id;
    private final java.time.Instant createdAt; // 한번 생성 된다면 바뀌지 않으니까 final
    private java.time.Instant updatedAt; // 아직 수정된적 없기 때문에 바뀌어야 함 null

    //User 개인만의 필드
    private String username;
    private String email;
    private String password;
    private UUID profileId;

    public User(String username, String email, String password, UUID profileId) {
        this.id = UUID.randomUUID(); // 겹치지 않는 고유한 id 를 만듬!
        this.createdAt = Instant.now(); //현재 시각 알림 (밀리/초 단위)
        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;

    }
    // getter 함수 정의 --> @Getter


    // update 메서드 정의
    public void update(String username, String email, String password, UUID profileId) {
        if(username != null) {
            this.username = username;
        }
        if(email != null) {
            this.email = email;
        }
        if(password != null) {
            this.password = password;
        }
        this.updatedAt = Instant.now();
        this.profileId = profileId;
    }
    @Override
    public String toString() {
        return "User{id= " +id + ", username= '" + username +"', email='" +email + "'}";
    }
}


