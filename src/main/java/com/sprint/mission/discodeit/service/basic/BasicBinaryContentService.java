package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicBinaryContentService implements BinaryContentService {

    private final BinaryContentRepository binaryContentRepository;

    @Override
    public BinaryContent create(BinaryContentCreateRequest request) {
        return binaryContentRepository.save(
                new BinaryContent(request.fileName(), request.contentType(), request.bytes())
        );
    }

    @Override
    public BinaryContent find(UUID binaryContentId) {
        return findBinaryContent(binaryContentId);
    }

    @Override
    public List<BinaryContent> findAllByIdIn(List<UUID> ids) {
        return binaryContentRepository.findAllByIdIn(ids);
    }

    @Override
    public void delete(UUID binaryContentId) {
        findBinaryContent(binaryContentId);
        binaryContentRepository.deleteById(binaryContentId);
    }

    private BinaryContent findBinaryContent(UUID binaryContentId) {
        return binaryContentRepository.findById(binaryContentId)
                .orElseThrow(() -> new NoSuchElementException("파일을 찾을 수 없습니다. id=" + binaryContentId));
    }
}