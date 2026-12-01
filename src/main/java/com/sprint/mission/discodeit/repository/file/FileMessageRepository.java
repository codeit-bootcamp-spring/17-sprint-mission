package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.MessageRepository;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class FileMessageRepository implements MessageRepository {
    private final Path filePath = Path.of("file-data", "messages.ser");
    @SuppressWarnings("unchecked")
    private Map<UUID, Message> load(){
        if(!Files.exists(filePath)){ //파일이 없으면 빈 맵 생성
            return new HashMap<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            return(Map<UUID, Message>) in.readObject(); // 파일에서 바이트로 읽어오고 객체로 변환 Map<UUID, Message>) 형태인걸 알려주기 위해 작성
        } catch (IOException | ClassNotFoundException e){ // 못읽어오거나 변환할때 클래스를 못찾는다면 에러
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e); //에러문구 출력, 에러저장
        }
    }
    private void write(Map<UUID,Message>data){
        try {
            Files.createDirectories(filePath.getParent());   // file-data 폴더가 없으면 만듭니다.
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data); //객체를 바이트로 변환하고 실제 파일에 기록
            }
        } catch (IOException e) {
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }
    @Override public Message save(Message message){
        Map<UUID,Message> data = load();
        data.put(message.getId(),message);
        write(data);
        return message;
    }
    @Override public Optional<Message> findById(UUID id){
        Map<UUID,Message> data = load();
        Message message = data.get(id);
        return Optional.ofNullable(message);
    }
    @Override public List<Message> findAll(){
        return new ArrayList<>(load().values());
    }
    @Override public boolean existsById(UUID id){
        return load().containsKey(id);
    }
    @Override public void deleteById(UUID id){
        Map<UUID,Message> data = load();
        data.remove(id);
        write(data);
    }
}
