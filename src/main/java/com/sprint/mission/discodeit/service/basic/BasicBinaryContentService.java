package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicBinaryContentService implements BinaryContentService {

    private final BinaryContentRepository binaryContentRepository;

    @Override
    public BinaryContent create(BinaryContentCreateRequest request) {
        BinaryContent content = new BinaryContent(request.fileName(), request.contentType(), request.bytes());
        binaryContentRepository.save(content);
        return content;
    }

    @Override
    public BinaryContent find(UUID id) {
        return binaryContentRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("콘텐츠를 찾을 수 없습니다. id:" + id));
    }

    @Override
    public List<BinaryContent> findAllIdIn(List<UUID> ids) {

        List<BinaryContent> contents = new ArrayList<>();
        for (UUID id : ids){
            contents.add(find(id));
        }
        return contents;
    }

    @Override
    public void delete(UUID id) {
        find(id);
        binaryContentRepository.deleteById(id);
    }
}
