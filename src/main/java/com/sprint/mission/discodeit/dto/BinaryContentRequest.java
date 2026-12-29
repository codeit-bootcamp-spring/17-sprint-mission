package com.sprint.mission.discodeit.dto;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;

public record BinaryContentRequest(String fileName, String contentType, byte[] bytes) {
    public static BinaryContentRequest of(MultipartFile file){
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            return new BinaryContentRequest(file.getOriginalFilename(), file.getContentType(), file.getBytes());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
