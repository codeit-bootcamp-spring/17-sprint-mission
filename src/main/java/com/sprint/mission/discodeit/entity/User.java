package com.sprint.mission.discodeit.entity;
import java.util.UUID;
import java.io.Serializable;
import lombok.Getter;
import java.time.Instant;

@Getter
public class User implements Serializable {
    //역직렬화 과정에서 클래스 버전 호환성 확인용
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private String username;
    private String email;
    private String password;

    public User(String username, String email, String password) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now(); //지금 시각
        this.username = username;
        this.email = email;
        this.password = password;
    }

    public void update(String username, String email, String password) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.updatedAt = Instant.now();
    }

    @Override
    public String toString() {
        return "User{id=" + id
                + ", username='" + username
                + "', email='" + email + "'}";
    }
}
