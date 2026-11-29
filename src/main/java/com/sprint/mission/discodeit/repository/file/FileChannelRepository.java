package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileChannelRepository implements ChannelRepository {

    Path directory = Paths.get(System.getProperty("user.dir"), "data");

    public FileChannelRepository(){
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
    public Channel save(Channel channel) {
        Path filePath = createFilePath(channel.getId());
        try(
                FileOutputStream fos = new FileOutputStream(filePath.toFile());
                ObjectOutputStream oos = new ObjectOutputStream(fos);
        ){
            oos.writeObject(channel);
        } catch (IOException e){
            throw new RuntimeException(e);
        }
        return channel;
    }

    @Override
    public boolean existsById(UUID channelId) {
        Path filePath = createFilePath(channelId);
        return Files.exists(filePath);
    }

    @Override
    public Channel findById(UUID channelId) {

        Path filePath = createFilePath(channelId);
        if (!Files.exists(filePath)) {
            System.out.println("채널 조회 실패: " + channelId);
            return null;
        }
        try(
                FileInputStream fis = new FileInputStream(filePath.toFile());
                ObjectInputStream ois = new ObjectInputStream(fis);
        ) {
            return (Channel) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("채널 조회 실패: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<Channel> findAll() {
        return load(directory);
    }


    @Override
    public void deleteById(UUID channelId) {
        try{
            Files.delete(createFilePath(channelId));
        }
        catch (IOException e){
            System.out.println("채널 삭제 실패: " + e.getMessage());
        }
    }
}
