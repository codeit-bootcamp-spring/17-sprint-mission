package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileMessageRepository implements MessageRepository {

    Path directory = Paths.get(System.getProperty("user.dir"), "data");
    public Path createFilePath(UUID messageId){
        return directory.resolve("MESSAGE-"+messageId.toString().concat(".ser"));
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
    public Message save(Message message) {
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

    @Override
    public Message findById(UUID messageId) {
        Path filePath = createFilePath(messageId);
        if (!Files.exists(filePath)) {
            System.out.println("메시지 조회 실패: " + messageId);
            return null;
        }
        try(
                FileInputStream fis = new FileInputStream(filePath.toFile());
                ObjectInputStream ois = new ObjectInputStream(fis);
        ) {
            return (Message) ois.readObject();

        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalArgumentException("메시지 조회 실패: " + e.getMessage());
        }
    }

    @Override
    public List<Message> findAll() {
        return load(directory);
    }

    @Override
    public boolean existsById(UUID messageId) {
        return false;
    }

    @Override
    public void deleteById(UUID messageId) {
        try{
            Files.delete(createFilePath(messageId));
        }
        catch (IOException e){
            System.out.println("메시지 삭제 실패: " + e.getMessage());
        }
    }
}
