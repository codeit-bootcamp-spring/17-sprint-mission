package com.sprint.mission.discodeit.entity;

import java.util.UUID;

//import java.io.Serializable;
//
//public class User implements Serializable{
//    private static final long serialVersionUID = 1L;
//}

public class User {
    // 공통 필드
    private final UUID id;
    private final Long createdAt; // 한번 생성 된다면 바뀌지 않으니까 final
    private Long updatedAt; // 아직 수정된적 없기 때문에 바뀌어야 함 null
    //User 개인만의 필드
    private String userName;
    private String email;
    private String password;

    public User(String userName, String email, String password) {
        this.id = UUID.randomUUID(); // 겹치지 않는 고유한 id 를 만듬!
        this.createdAt = System.currentTimeMillis(); //현재 시각 알림 (밀리/초 단위)
        this.userName = userName;
        this.email = email;
        this.password = password;

    }

    // getter 함수 정의
    public UUID getId() {return id;}
    public Long getCreatedAt() { return createdAt; }
    public Long getUpdatedAt() { return updatedAt; }
    public String getUserName() { return userName; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }

    // update 메서드 정의
    public void update(String userName, String email, String password) {
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.updatedAt = System.currentTimeMillis();  //
    }
    @Override
    public String toString() {
        return "User{id= " +id + ", username= '" +userName +"', email='" +email + "'}";
    }
}

