package com.sprint.mission.discodeit.service.file;

/*
create():
    비즈니스 로직
    - 메시지를 작성한 사용자와 채널의 존재 여부 확인
    - 새로운 Message 객체 생성

    저장
    - load() -> 파일에서 기존 메시지 데이터 읽어오기
    - data.put() -> 새로운 메시지 정보를 Map에 추가
    - save(data) -> 변경된 Map을 파일에 덮어쓰기

find():
    비즈니스 로직
    - 조회한 메시지가 null이면 예외 발생

    저장
    - load().get(messageId) -> 파일에서 데이터를 읽고 ID로 메시지 조회

findAll():
    저장
    - load().values() -> 파일에서 전체 메시지 데이터 읽어오기
    - new ArrayList<>() -> 조회한 메시지들을 List로 반환

update():
    비즈니스 로직
    - 수정할 메시지가 존재하지 않으면 예외 발생
    - 메시지 내용을 새로운 내용으로 수정

    저장
    - load() -> 파일에서 기존 메시지 데이터 읽어오기
    - data.get(messageId) -> 수정할 메시지 조회
    - save(data) -> 수정된 Map을 파일에 덮어쓰기

delete():
    비즈니스 로직
    - 삭제할 메시지가 존재하지 않으면 예외 발생

    저장
    - load() -> 파일에서 기존 메시지 데이터 읽어오기
    - data.remove(messageId) -> Map에서 해당 메시지 제거
    - save(data) -> 변경된 Map을 파일에 덮어쓰기
*/

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FileMessageService implements MessageService {
    private final Path filePath = Path.of("file-data","messages.ser");

    //저장로직
    @SuppressWarnings("unchecked")
    private Map<UUID,Message> load(){
        if(!Files.exists(filePath)){
            return new HashMap<>();
        }
        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            return(Map<UUID, Message>) in.readObject();
        }catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("파일을 읽지 못했습니다: "+filePath,e);
        }
    }
    private void save(Map<UUID, Message> data){
        try{
            Files.createDirectories(filePath.getParent());
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
                out.writeObject(data);
            }
        }catch (IOException e){
            throw new RuntimeException("파일에 쓰지 못했습니다." + filePath,e);
        }
    }
    @Override
    public Message create(UUID channelId,UUID authorId,String content){
        Map<UUID,Message>data = load();
        Message message = new Message(channelId,authorId,content);
        data.put(message.getId(),message);
        save(data);
        return message;
    }
    @Override
    public Message find(UUID MessageId){
        Message message = load().get(MessageId);
        if(message == null){
            throw new IllegalArgumentException("메세지를 찾을 수 없습니다. Id=" + MessageId);
        }
        return message;
    }

    @Override
    public List<Message> findAll(){
        return new ArrayList<>(load().values());
    }
    @Override
    public Message update(UUID MessageId,String content){
        Map<UUID, Message> data = load();
        Message message = data.get(MessageId);
        if(message == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id="+MessageId);
        }
        message.update(content);
        save(data);
        return message;

    }
    @Override
    public void delete(UUID MessageId){
        Map<UUID, Message> data = load();
        if (data.remove(MessageId) == null) {
            throw new IllegalArgumentException("채널를 찾을 수 없습니다. id=" + MessageId);
        }
        data.remove(MessageId);
        save(data);
    }


}
