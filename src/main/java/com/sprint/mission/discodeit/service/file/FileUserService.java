package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileUserService implements UserService{

    Path directory = Paths.get(System.getProperty("user.dir"), "data");

    public FileUserService(){
        init (directory);
    }

    // 직렬화
    public static void init(Path directory){
        if (!Files.exists(directory)){
            try{
                Files.createDirectories(directory);
            } catch (IOException e){
                throw new RuntimeException(e);
            }
        }
    }

    public Path createFilePath(UUID userId){
        return directory.resolve("USER-"+userId.toString().concat(".ser"));
    }

    public static <T> void save(Path filePath, T data){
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

    // CRUD
    @Override
    public User create(String userName, String email, String password) {
        User user = new User(userName, email, password);
        save(createFilePath(user.getId()), user);

        return user;
    }

    @Override
    public User find(UUID userId) {

        Path filePath = createFilePath(userId);
        User user;
        try(
                FileInputStream fis = new FileInputStream(filePath.toFile());
                ObjectInputStream ois = new ObjectInputStream(fis);
                ) {
            if (!Files.exists(filePath)) {
                throw new IOException();
            }
            user =  (User) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("사용자 조회 실패: " + e.getMessage());
            return null;
        }
        return user;
    }

    @Override
    public List<User> findAll() {
        return load(directory);
    }

    @Override
    public User update(UUID userId, String userName, String email, String password) {
        try{
            User user = find(userId);
            if (user == null){
                throw new IllegalArgumentException();
            }
            user.setUserName(userName);
            user.setEmail(email);
            user.setPassword(password);

            save(createFilePath(user.getId()), user);
            return user;

        } catch (IllegalArgumentException e){
            System.out.println("사용자 수정 실패: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void delete(UUID userId) {
        try{
            Files.delete(createFilePath(userId));
        }
        catch (IOException e){
            System.out.println("사용자 삭제 실패: " + e.getMessage());
        }
    }
}
