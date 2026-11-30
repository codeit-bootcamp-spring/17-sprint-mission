package com.sprint.mission.discodeit.entity;
import java.io.Serializable;
import java.util.UUID;
public class User implements Serializable {
    private static final long serialVersionUID = 1L;   // 클래스 버전 번호
    private final UUID id;
    private final Long createdAt = System.currentTimeMillis();
    private Long updatedAt;

    private String username;
    private String email;
    private String password;

    public User(String username, String email, String password){
        this.id = UUID.randomUUID();
        this.username = username;
        this.email = email;
        this.password = password;
        this.updatedAt = System.currentTimeMillis();

    }

    public UUID getId() {
        return id;
    }

    public User(UUID id) {
        this.id = id;
    }

    public Long getCreatedAt() {
        return createdAt;
    }

    public Long getUpdatedAt() {
        return updatedAt;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }
    public void update(String username, String email, String password){
        this.username = username;
        this.email = email;
        this.password = password;
        this.updatedAt = System.currentTimeMillis();
    }
    @Override
    public String toString() {
        return "User{id=" + id + ", username='" + username + "', email='" + email + "'}";
    }

}
