package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.file.FileUserRepository;
import com.sprint.mission.discodeit.service.UserService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileUserService implements UserService{

    FileUserRepository fileUserRepository = new FileUserRepository();

    Path directory = Paths.get(System.getProperty("user.dir"), "data");

    public FileUserService(){
        init (directory);
    }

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

    // CRUD
    @Override
    public User create(String userName, String email, String password) {
        User user = new User(userName, email, password);
        fileUserRepository.save(createFilePath(user.getId()), user);

        return user;
    }

    @Override
    public User find(UUID userId) {
        try{
            return fileUserRepository.findById(userId);
        } catch (IllegalArgumentException e){
            return null;
        }
    }

    @Override
    public List<User> findAll() {
        return fileUserRepository.findAll();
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

            fileUserRepository.save(createFilePath(user.getId()), user);
            return user;

        } catch (IllegalArgumentException e){
            System.out.println("사용자 수정 실패: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void delete(UUID userId) {
        fileUserRepository.deleteById(userId);
    }
}
