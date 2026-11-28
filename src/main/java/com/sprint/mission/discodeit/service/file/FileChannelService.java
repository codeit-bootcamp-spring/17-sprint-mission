package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileChannelService implements ChannelService {

    Path directory = Paths.get(System.getProperty("user.dir"), "data");

    public FileChannelService(){
        init(directory);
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

    public Path createFilePath(UUID channelId){
        return directory.resolve("CHANNEL-"+channelId.toString().concat(".ser"));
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
//    public static <Channel> List<Channel> load(Path directory){
//        if (Files.exists(directory)){
//            try{
//                List<Channel> list = Files.list(directory)
//                        .map(path -> {
//                            try(
//                                    FileInputStream fis = new FileInputStream(path.toFile());
//                                    ObjectInputStream ois = new ObjectInputStream(fis);
//                            ) {
//                                Object data = ois.readObject();
//                                Channel channel = (Channel)data;
//                                return (Channel) data;
//                            } catch (IOException | ClassNotFoundException e){
//                                throw new RuntimeException(e);
//                            }
//                        })
//                        .toList();
//                return list;
//            } catch (IOException e){
//                throw new RuntimeException(e);}
//        }
//        else{
//            return new ArrayList<>();
//        }
//    }
public static <T> List<T> load(Path directory){
    if (Files.exists(directory)){
        try{
            List<T> list = Files.list(directory)
                    .filter(path -> {
                        return path.getFileName().toString().startsWith("CHANNEL-");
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
    public Channel create(ChannelType channelType, String channelName, String channelDesc) {
        Channel channel = new Channel(channelType, channelName, channelDesc);
        save(createFilePath(channel.getId()), channel);

        return channel;
    }

    @Override
    public Channel find(UUID channelId) {
        Path filePath = createFilePath(channelId);
        Channel channel;
        try(
                FileInputStream fis = new FileInputStream(filePath.toFile());
                ObjectInputStream ois = new ObjectInputStream(fis);
        ) {
            if (!Files.exists(filePath)) {
                throw new IOException();
            }
            channel =  (Channel) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("채널 조회 실패: " + e.getMessage());
            return null;
        }
        return channel;
    }

    @Override
    public List<Channel> findAll() {
        return load(directory);
    }

    @Override
    public Channel update(UUID channelId, ChannelType channelType, String channelName, String channelDesc) {
        try{
            Channel channel = find(channelId);
            if (channel == null){
                throw new IllegalArgumentException();
            }
            channel.setChannelType(channelType);
            channel.setChannelName(channelName);
            channel.setChannelDesc(channelDesc);

            save(createFilePath(channel.getId()), channel);
            return channel;

        } catch (IllegalArgumentException e){
            System.out.println("채널 수정 실패: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void delete(UUID channelId) {
        try{
            Files.delete(createFilePath(channelId));
        }
        catch (IOException e){
            System.out.println("채널 삭제 실패: " + e.getMessage());
        }

    }
}
