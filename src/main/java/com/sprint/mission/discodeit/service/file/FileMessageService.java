package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.file.FileMessageRepository;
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
    FileMessageRepository fileMessageRepository = new FileMessageRepository();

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

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        Channel channel = fileChannelService.find(channelId);
        User user = fileUserService.find(authorId);

        try{
            if (channel == null || user == null){
                throw new IllegalArgumentException();
            }
            Message message = new Message(content, channelId, authorId);
            fileMessageRepository.save(createFilePath(message.getId()), message);

            return message;
        } catch (IllegalArgumentException e){
            System.out.println("메시지 생성 실패: " + e.getMessage());

            return null;
        }
    }

    @Override
    public Message find(UUID messageId) {
        try{
            return fileMessageRepository.findById(messageId);
        } catch (IllegalArgumentException e){
            return null;
        }
    }

    @Override
    public List<Message> findAll() {
        return fileMessageRepository.findAll();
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

            fileMessageRepository.save(createFilePath(message.getId()), message);
            return message;

        } catch (IllegalArgumentException e){
            System.out.println("메시지 수정 실패: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void delete(UUID messageId) {
        fileMessageRepository.deleteById(messageId);
    }
}
