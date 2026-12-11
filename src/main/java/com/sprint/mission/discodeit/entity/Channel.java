package com.sprint.mission.discodeit.entity;
import java.util.UUID;
import java.io.Serializable;
import lombok.Getter;
import java.time.Instant;

@Getter
public class Channel implements Serializable {
    private static final long serialVersionUID = 1L;

    private final UUID id;
    private final Instant createdAt;
    private Instant updatedAt;

    private ChannelType type;
    private String name;
    private String description;

    public Channel(ChannelType type, String name, String description) {
        this.id = UUID.randomUUID();
        this.createdAt = Instant.now();
        this.type = type;
        this.name = name;
        this.description = description;
    }

    public void update(ChannelType type, String name, String description) {
        this.type = type;
        this.name = name;
        this.description = description;
        this.updatedAt = Instant.now();
    }
    @Override
    public String toString() {
        return "Channel{id=" + id
                + ", type=" + type
                + ", name='" + name
                + "', description='" +description + "'}";
    }
}
