package com.sprint.mission.discodeit.entity;

import lombok.Getter;

@Getter
public class User extends Entity{
    private static final long serialVersionUID = 1L;

    private String name;
    private String email;
    private String nickname;

    public User(String name, String email, String nickname){
        this.name = name;
        this.nickname = nickname;
        this.email = email;
    }

    public void updateName(String name){
        this.name = name;
        updateTimestamp();
    }

}
