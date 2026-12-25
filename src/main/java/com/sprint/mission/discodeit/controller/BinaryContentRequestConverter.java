package com.sprint.mission.discodeit.controller;

import com.sprint.mission.discodeit.dto.BinaryContentCreateRequest;
import com.sprint.mission.discodeit.dto.ErrorResponseDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BinaryContentRequestConverter {
    private  BinaryContentRequestConverter(){}

    public static Optional<BinaryContentCreateRequest> toRequest(MultipartFile file){
        if(file == null || file.isEmpty()){
            return Optional.empty();
        }

        try{
            BinaryContentCreateRequest request = new BinaryContentCreateRequest(
                    file.getOriginalFilename(),
                    file.getContentType(),
                    file.getBytes()
            );
            return Optional.of(request);
        }catch (IOException e){
            throw new IllegalStateException("파일을 읽는 중 오류가 발생했습니다: " + file.getOriginalFilename(), e);
        }
    }

    public static List<BinaryContentCreateRequest> toRequests(List<MultipartFile> files){
        if(files == null || files.isEmpty()){
            return List.of();
        }

        return files.stream()
                .map(BinaryContentRequestConverter::toRequest)
                .flatMap(Optional::stream)
                .toList();
    }
}
