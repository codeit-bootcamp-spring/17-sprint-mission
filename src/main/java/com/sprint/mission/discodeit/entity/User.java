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

    private UUID profileId; //프로필 이미지의 id, 없으면 null

    public User(String username, String email, String password, UUID profileId) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now(); //지금 시각
        this.username = username;
        this.email = email;
        this.password = password;

        this.profileId = profileId;
    }

    public void update(String username, String email, String password, UUID profileId) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.profileId = profileId;
        this.updatedAt = Instant.now();
    }

    @Override
    public String toString() {
        return "User{id=" + id
                + ", username='" + username
                + "', email='" + email + "'}";
    }
}
