package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.exception.CommonErrorCode;
import com.sprint.mission.discodeit.exception.CommonException;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BinaryContentRequestConverter {

    private BinaryContentRequestConverter() {
    }

    public static Optional<BinaryContentCreateRequest> toRequest(MultipartFile file) {
        if (file == null || file.isEmpty())
            return Optional.empty();

        String fileName = file.getOriginalFilename();
        String contentType = file.getContentType();

        if(!StringUtils.hasText(fileName) || !StringUtils.hasText(contentType))
            throw new CommonException(CommonErrorCode.INVALID_FILE);

        try {
            BinaryContentCreateRequest request = new BinaryContentCreateRequest(
                    fileName,
                    contentType,
                    file.getBytes()
            );
            return Optional.of(request);
        } catch (IOException e) {
            throw new CommonException(CommonErrorCode.FILE_READ_ERROR, e);
        }
    }

    public static List<BinaryContentCreateRequest> toRequests(List<MultipartFile> files) {
        List<BinaryContentCreateRequest> requests = new ArrayList<>();
        if(files == null)
            return requests;
        for(MultipartFile file : files) {
            toRequest(file).ifPresent(requests::add);
        }
        return requests;
    }
}
