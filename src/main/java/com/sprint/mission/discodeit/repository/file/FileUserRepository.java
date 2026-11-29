package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.UserRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileUserRepository implements UserRepository {

    Path directory = Paths.get(System.getProperty("user.dir"), "data");

    public Path createFilePath(UUID userId){
        return directory.resolve("USER-"+userId.toString().concat(".ser"));
    }

    @Override
    public User save(User user) {
        return null;
    }

    @Override
    public <T> void save(Path filePath, T data) {
        try(
                FileOutputStream fos = new FileOutputStream(filePath.toFile());
                ObjectOutputStream oos = new ObjectOutputStream(fos);
        ){
            oos.writeObject(data);
        } catch (IOException e){
            throw new RuntimeException(e);
        }
    }

    public static <T> List<T> load(Path directory){
        if (Files.exists(directory)){
            try{
                List<T> list = Files.list(directory)
                        .filter(path -> {
                            return path.getFileName().toString().startsWith("USER-");
                        })
                        .map(path -> {
                            try(
                                    FileInputStream fis = new FileInputStream(path.toFile());
                                    ObjectInputStream ois = new ObjectInputStream(fis);
                            ) {
                                Object data = ois.readObject();
                                return (T) data;
                            } catch (IOException | ClassNotFoundException e){
                                throw new RuntimeException(e);
                            }
                        })
                        .toList();
                return list;
            } catch (IOException e){
                throw new RuntimeException(e);}
        }
        else{
            return new ArrayList<>();
        }
    }

    @Override
    public User findById(UUID userId) {

        Path filePath = createFilePath(userId);
        if (!Files.exists(filePath)) {
            System.out.println("사용자 조회 실패: " + userId);
            return null;
        }
        try(
                FileInputStream fis = new FileInputStream(filePath.toFile());
                ObjectInputStream ois = new ObjectInputStream(fis);
        ) {
            return (User) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalArgumentException("사용자 조회 실패: " + e.getMessage());
            //System.out.println("사용자 조회 실패: " + e.getMessage());
        }
    }

    @Override
    public List<User> findAll() {
        return load(directory);
    }

    @Override
    public boolean existsById(UUID userId) {
        return false;
    }

    @Override
    public void deleteById(UUID userId) {
        try{
            Files.delete(createFilePath(userId));
        }
        catch (IOException e){
            System.out.println("사용자 삭제 실패: " + e.getMessage());
        }
    }
}