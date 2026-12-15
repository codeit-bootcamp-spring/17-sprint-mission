package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BinaryContentRequestConverter {

    //객체를 만들지 않고 클래스 이름으로 바로 쓰기 때문에 생성자를 막아둠
    private BinaryContentRequestConverter(){}

    public static Optional<BinaryContentCreateRequest> toRequest(MultipartFile file){
        if (file == null || file.isEmpty()){
            return Optional.empty();
        }
        try{
            BinaryContentCreateRequest request = new BinaryContentCreateRequest(
                    file.getOriginalFilename(), file.getContentType(), file.getBytes());
            return Optional.of(request);

        } catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    public static List<BinaryContentCreateRequest> toRequests(List<MultipartFile> files){
        List<BinaryContentCreateRequest> requests = new ArrayList<>();

        if (files == null){
            return requests;
        }
        for (MultipartFile file : files){
            toRequest(file).ifPresent(content -> requests.add(content));
        }
        return requests;
    }
}
