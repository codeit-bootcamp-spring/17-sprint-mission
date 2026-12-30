package com.sprint.mission.discodeit.utils;

import com.sprint.mission.discodeit.exception.CommonErrorCode;
import com.sprint.mission.discodeit.exception.CommonException;
import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
public final class SerializedFileStore {

    private SerializedFileStore() {
    }

    public static <T extends Serializable> void serialize(T object, Path path) {
        Path dir = createPath(path.getParent());
        Path temp = null;

        try {
            temp = Files.createTempFile(dir, "temp_", ".tmp");
            try (FileOutputStream fos = new FileOutputStream(temp.toFile());
                 ObjectOutputStream oos = new ObjectOutputStream(fos)) {
                oos.writeObject(object);
            }
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new CommonException(CommonErrorCode.FILE_WRITE_ERROR, e);
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException e) {
                    log.warn("임시 파일 삭제 실패: {}", temp, e);
                }
            }
        }
    }

    public static <T extends Serializable> Optional<T> deserialize(Class<T> objectType, Path path) {

        try (InputStream is = Files.newInputStream(path);
             ObjectInputStream ois = new ObjectInputStream(is)) {
            return Optional.of(objectType.cast(ois.readObject()));
        } catch (NoSuchFileException | FileNotFoundException e) {
            return Optional.empty();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new CommonException(CommonErrorCode.FILE_READ_ERROR, e);
        }
    }

    public static List<Path> findAllByDirectory(Path dir) {
        try (Stream<Path> paths = Files.list(dir)) {
            return paths
                    .filter(Files::isRegularFile)
                    .collect(Collectors.toList());
        } catch (NoSuchFileException e) {
            return new ArrayList<>();
        } catch (IOException e) {
            throw new CommonException(CommonErrorCode.DIRECTORY_READ_ERROR, e);
        }
    }

    public static void deleteFile(Path path) {
        try {
            Files.deleteIfExists(path);
        } catch (IOException e) {
            throw new CommonException(CommonErrorCode.FILE_DELETE_ERROR, e);
        }
    }

    private static Path createPath(Path path) {
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new CommonException(CommonErrorCode.DIRECTORY_CREATE_ERROR, e);
        }
        return path;
    }
}
