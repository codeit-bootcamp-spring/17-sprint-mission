package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.request.BinaryContentCreateRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// 업로드된 파일(MultipartFile)을 Service가 받는 BinaryContentCreateRequest로 바꾸는 클래스입니다.
// MultipartFile은 HTTP 요청을 다루는 타입이라 이 클래스도 controller 패키지에 둡니다.
public final class BinaryContentRequestConverter {

    // 객체를 만들지 않고 클래스 이름으로 바로 쓰는 클래스라 생성자를 막아 둡니다.
    private BinaryContentRequestConverter() {
    }

    // 파일 하나를 바꿉니다. 파일이 없으면 Optional.empty()를 돌려줍니다.
    public static Optional<BinaryContentCreateRequest> toRequest(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Optional.empty();
        }
        try {
            BinaryContentCreateRequest request = new BinaryContentCreateRequest(
                    file.getOriginalFilename(),   // 올린 파일의 원래 이름
                    file.getContentType(),        // 파일 형식 (예: image/png)
                    file.getBytes()               // 파일 내용
            );
            return Optional.of(request);
        } catch (IOException e) {
            // 파일 내용을 읽다가 실패한 경우입니다.
            throw new RuntimeException(e);
        }
    }

    // 파일 여러 개를 바꿉니다. 파일이 하나도 없으면 빈 리스트를 돌려줍니다.
    public static List<BinaryContentCreateRequest> toRequests(List<MultipartFile> files) {
        List<BinaryContentCreateRequest> requests = new ArrayList<>();
        if (files == null) {
            return requests;
        }
        for (MultipartFile file : files) {
            // 빈 파일은 건너뛰고 내용이 있는 파일만 담습니다.
            toRequest(file).ifPresent(requests::add);
        }
        return requests;
    }
}