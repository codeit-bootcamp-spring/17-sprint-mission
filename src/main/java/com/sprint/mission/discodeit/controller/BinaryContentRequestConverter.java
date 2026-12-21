package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

//바이너리데이터로 업로드한 파일을 서비스가 받을수 있는 형태로 변환하는 클래스 메시지컨트롤러도 같이씀
// MultipartFile으 HTTP 요청을 다루는 타입이라서 이 클래스도 controller 패키지에 둡니다.
@Component
public class BinaryContentRequestConverter {
    private BinaryContentRequestConverter() {

    }
    //파일 하나를 바꿉니다. 파일이 없으면 Optional.empty()를 돌려줍니다.
    public static Optional<BinaryContentCreateRequest> toRequest(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return Optional.empty();
        }
        try {
            BinaryContentCreateRequest request = new BinaryContentCreateRequest(
                    file.getOriginalFilename(), // 올린 파일의 원래 이름
                    file.getContentType(), // 파일형식
                    file.getBytes() // 파일 내용
            );
            return Optional.of(request);
        }catch (IOException e ) {
            // 파일 내용을 읽다가 실패한 경우
            throw new RuntimeException(e);
        }
    }

    // 파일 여러개 바꾸기. 파일이 없다면 빈 리스트 리턴
    public static List<BinaryContentCreateRequest> toRequest(List<MultipartFile> files) {
        List<BinaryContentCreateRequest> requests =new ArrayList<>();
        if (files == null) {
            return requests;
        }
        for (MultipartFile file : files) {
            toRequest(file).ifPresent(requests::add); // isPresent -> Optional 객체 안에 값이 존재하는지 null 이 "아닌지" 확인해 true false를 돌려줌
        }
        return requests;
    }
}
