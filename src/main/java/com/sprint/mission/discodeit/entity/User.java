package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.util.UUID;

@Getter
public class User extends Entity{
    private static final long serialVersionUID = 1L;

    private String name;
    private String email;
    private String nickname;
    private UUID profileId;

    public User(String name, String email, String nickname, UUID profileId){
        this.name = name;
        this.nickname = nickname;
        this.email = email;
        this.profileId = profileId;
    }

    public void updateName(String name){
        this.name = name;
        updateTimestamp();
    }

}
