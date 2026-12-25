package com.sprint.mission.discodeit.entity;

import lombok.Getter;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

import static org.apache.logging.log4j.util.Strings.isBlank;

@Getter
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private String username;
    private String email;
    private String password;
    private UUID profileId;

    public User(String username, String email, String password, UUID profileId){
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();

        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;
    }

    public void update(String username, String email, String password, UUID profileId){
        if(username != null && !username.isBlank()){
            this.username = username;
        }
        if(email != null && !email.isBlank()){
            this.email = email;
        }
        if(password != null && !password.isBlank()){
            this.password = password;
        }
        this.updatedAt = Instant.now();
        if(profileId != null){
            this.profileId = profileId;
        }
    }
    @Override
    public String toString(){
        return "User{id=" + id + ", username='" + username + "', email='" + email + "'}";
    }
}
