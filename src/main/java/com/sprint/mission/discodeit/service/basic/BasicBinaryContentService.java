package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.BinaryContentDto;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.service.BinaryContentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicBinaryContentService implements BinaryContentService {
    private final BinaryContentRepository binaryContentRepository;


    private BinaryContentDto toDto(BinaryContent binaryContent){
        return new BinaryContentDto(binaryContent.getFileName(), binaryContent.getContentType(), binaryContent.getBytes(), binaryContent.getCreatedAt());
    }

    private BinaryContent findBinaryContent(UUID id){
        return binaryContentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("BinaryContent를 찾을 수 없습니다." + id));
    }

    @Override
    public BinaryContentDto create(BinaryContentCreateRequest request){
        BinaryContent binaryContent = new BinaryContent(
                request.filename(),
                request.contentType(),
                request.bytes());

        binaryContentRepository.save(binaryContent);

        return toDto(binaryContent);
    }

    @Override
    public BinaryContentDto find(UUID id){
        return toDto(findBinaryContent(id));
    }

    @Override
    public List<BinaryContentDto> findAllByIdIn(List<UUID> ids){
        return binaryContentRepository.findAll().stream()
                .filter(b -> ids.contains(b.getId()))
                .map(this::toDto)
                .toList();
    }

    @Override
    public void delete(UUID id){
        BinaryContent binaryContent = findBinaryContent(id);

        binaryContentRepository.delete(binaryContent.getId());
    }
}
