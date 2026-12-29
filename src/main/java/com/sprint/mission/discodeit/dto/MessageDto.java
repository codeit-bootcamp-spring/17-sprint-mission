package com.sprint.mission.discodeit.dto;

import com.sprint.mission.discodeit.entity.Message;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MessageDto(UUID id, UUID authorId, UUID channelId, List<UUID> attachmentIds, String content, Instant createdAt, Instant updatedAt) {
    public static MessageDto of(Message message){
        return new MessageDto(
                message.getId(), message.getAuthorId(), message.getChannelId(), message.getAttachmentIds(), message.getContent(), message.getCreatedAt(), message.getUpdatedAt()
        );
    }
}
