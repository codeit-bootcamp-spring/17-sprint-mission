package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.exception.BusinessException;
import com.sprint.mission.discodeit.exception.BusinessErrorCode;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.service.BinaryContentService;
import com.sprint.mission.discodeit.utils.ValidationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicBinaryContentService implements BinaryContentService {
    // --- Fields ---
    private final BinaryContentRepository binaryContentRepository;

    // --- BinaryContentService Implementation ---
    @Override
    public BinaryContentDto create(BinaryContentCreateRequest request) {
        ValidationUtils.requireNonNull(request, "request");

        BinaryContent binaryContent = new BinaryContent(request.fileName(), request.contentType(), request.bytes());
        binaryContentRepository.save(binaryContent);
        return toDto(binaryContent);
    }

    @Override
    public BinaryContentDto find(UUID id) {
        BinaryContent binaryContent = binaryContentRepository.findById(id)
                .orElseThrow(() -> new BusinessException(BusinessErrorCode.BINARY_CONTENT_NOT_FOUND));

        return toDto(binaryContent);
    }

    @Override
    public List<BinaryContentDto> findAllByIdIn(List<UUID> ids) {
        List<BinaryContent> binaryContents = binaryContentRepository.findAllByIdIn(ids);

        return binaryContents.stream().map(this::toDto).toList();
    }

    @Override
    public void delete(UUID id) {
        binaryContentRepository.deleteById(id);
    }

    // --- Private Methods ---
    private BinaryContentDto toDto(BinaryContent binaryContent) {
        return new BinaryContentDto(
                binaryContent.getId(),
                binaryContent.getCreatedAt(),
                binaryContent.getFileName(),
                binaryContent.getContentType(),
                binaryContent.getBytes()
        );
    }
}
