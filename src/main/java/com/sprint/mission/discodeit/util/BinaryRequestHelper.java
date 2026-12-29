package com.sprint.mission.discodeit.util;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Component
public class BinaryRequestHelper {


    public Optional<BinaryContentCreateRequest> toBinaryRequest(MultipartFile file){
        if (file.isEmpty())
            return Optional.empty();

        try {
            return Optional.of(new BinaryContentCreateRequest(
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getBytes()
            ));

        } catch (IOException e) {
            throw new RuntimeException("파일 읽기를 실패하였습니다", e);
        }
    }
}
