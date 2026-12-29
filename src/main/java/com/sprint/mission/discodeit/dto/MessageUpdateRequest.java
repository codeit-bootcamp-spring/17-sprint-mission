package com.sprint.mission.discodeit.dto;

import java.util.List;
import java.util.UUID;

//public record MessageUpdateRequest(UUID messageId, UUID userId/*요청자 ID*/, List<BinaryContentRequest> attachments, String text) {
//}
public record MessageUpdateRequest(String newContent) {
}
