package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.util.UUID;

@Getter
public class User extends Entity{
    private static final long serialVersionUID = 1L;

    private String name;
    private String email;
    private String password;
    private UUID profileId;

    public User(String name, String email, String password, UUID profileId){
        this.name = name;
        this.password = password;
        this.email = email;
        this.profileId = profileId;
    }

    public void updateName(String name){
        this.name = name;
        updateTimestamp();
    }

    public void updateEmail(String email){
        this.email = email;
        updateTimestamp();
    }

    public void updatePassword(String password){
        this.password = password;
        updateTimestamp();
    }

    public void updateProfile(UUID profileId){
        this.profileId = profileId;
        updateTimestamp();
    }

}
