package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.MessageService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileMessageService implements MessageService {

    FileUserService fileUserService;
    FileChannelService fileChannelService;

    Path directory = Paths.get(System.getProperty("user.dir"), "data");

    public FileMessageService(FileUserService fileUserService, FileChannelService fileChannelService){
        this.fileUserService = fileUserService;
        this.fileChannelService = fileChannelService;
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
        return directory.resolve("MESSAGE-"+userId.toString().concat(".ser"));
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
                            return path.getFileName().toString().startsWith("MESSAGE-");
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
    public Message create(String content, UUID channelId, UUID authorId) {
        Channel channel = fileChannelService.find(channelId);
        User user = fileUserService.find(authorId);
        try{
            if (channel == null || user == null){
                throw new IllegalArgumentException();
            }
            Message message = new Message(content, channelId, authorId);
            save(createFilePath(message.getId()), message);

            return message;
        } catch (IllegalArgumentException e){
            System.out.println("메시지 생성 실패: " + e.getMessage());

            return null;
        }
    }

    @Override
    public Message find(UUID messageId) {
        Path filePath = createFilePath(messageId);
        Message message;
        try(
                FileInputStream fis = new FileInputStream(filePath.toFile());
                ObjectInputStream ois = new ObjectInputStream(fis);
        ) {
            if (!Files.exists(filePath)) {
                throw new IOException();
            }
            message = (Message)ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("메시지 조회 실패: " + e.getMessage());
            return null;
        }
        return message;
    }

    @Override
    public List<Message> findAll() {
        return load(directory);
    }

    @Override
    public Message update(UUID messageId, String content, UUID channelId) {
        try{
            Message message = find(messageId);
            Channel channel = fileChannelService.find(channelId);
            if (message == null || channel == null){
                throw new IllegalArgumentException();
            }
            message.setContent(content);
            message.setChannelId(channelId);

            save(createFilePath(message.getId()), message);
            return message;

        } catch (IllegalArgumentException e){
            System.out.println("메시지 수정 실패: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void delete(UUID messageId) {
        try{
            Files.delete(createFilePath(messageId));
        }
        catch (IOException e){
            System.out.println("메시지 삭제 실패: " + e.getMessage());
        }
    }
}
