package com.sprint.mission.discodeit.entity;

import lombok.Getter;

@Getter
public class Channel extends Entity{
    private static final long serialVersionUID = 1L;

    private ChannelType type;
    private String name;
    private String description;

    public Channel(ChannelType type, String name, String description){
        this.type = type;
        this.name = name;
        this.description = description;
    }

    public void updateName(String name){
        this.name = name;
        updateTimestamp();
    }

    public void updateDescription(String description){
        this.description = description;
        updateTimestamp();
    }

}
