package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

public class MultipartFileConverter {

    private MultipartFileConverter() {
    }

    // 파일 1개 (프로필 이미지)
    public static Optional<BinaryContentCreateRequest> toRequest(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(new BinaryContentCreateRequest(
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getBytes()
            ));
        } catch (IOException e) {
            throw new UncheckedIOException("업로드한 파일을 읽을 수 없습니다.", e);
        }
    }

    // 파일 여러 개 (메시지 첨부)
    public static List<BinaryContentCreateRequest> toRequests(List<MultipartFile> files) {
        if (files == null) {
            return List.of();
        }
        return files.stream()
                .map(MultipartFileConverter::toRequest)   // 파일마다 Optional로 변환
                .flatMap(Optional::stream)                // 빈 Optional(빈 파일)은 빼고 꺼냄
                .toList();
    }
}
