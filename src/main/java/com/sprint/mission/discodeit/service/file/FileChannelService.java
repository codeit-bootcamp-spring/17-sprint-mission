package com.sprint.mission.discodeit.service.file;

/*
create():
    비즈니스 로직
    - 새로운 Channel 객체 생성

    저장
    - load() -> 파일에서 기존 채널 데이터 읽어오기
    - data.put() -> 새로운 채널 정보를 Map에 추가
    - save(data) -> 변경된 Map을 파일에 덮어쓰기

find():
    비즈니스 로직
    - 조회한 채널이 null이면 예외 발생

    저장
    - load().get(channelId) -> 파일에서 데이터를 읽고 ID로 채널 조회

findAll():
    저장
    - load().values() -> 파일에서 전체 채널 데이터 읽어오기
    - new ArrayList<>() -> 조회한 채널들을 List로 반환

update():
    비즈니스 로직
    - 수정할 채널이 없으면 예외 발생
    - 채널의 정보를 새로운 정보로 수정

    저장
    - load() -> 파일에서 기존 채널 데이터 읽어오기
    - data.get(channelId) -> 수정할 채널 조회
    - save(data) -> 수정된 Map을 파일에 덮어쓰기

delete():
    비즈니스 로직
    - 삭제할 채널이 존재하지 않으면 예외 발생

    저장
    - load() -> 파일에서 기존 채널 데이터 읽어오기
    - data.remove(channelId) -> Map에서 해당 채널 제거
    - save(data) -> 변경된 Map을 파일에 덮어쓰기
*/
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.service.ChannelService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class FileChannelService implements ChannelService {
    private final Path filePath = Path.of("file-data","channels.ser");

    //저장로직
    @SuppressWarnings("unchecked")
    private Map<UUID,Channel> load(){
        if(!Files.exists(filePath)){
            return new HashMap<>();
        }
        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            return(Map<UUID, Channel>) in.readObject();
        }catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("파일을 읽지 못했습니다: "+filePath,e);
        }
    }
    private void save(Map<UUID, Channel> data){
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
    public Channel create(ChannelType type, String channelName, String description){
        Map<UUID,Channel>data = load();
        Channel channel = new Channel(type, channelName, description);
        data.put(channel.getId(),channel);
        save(data);
        return channel;
    }
    @Override
    public Channel find(UUID channelId){
        Channel channel = load().get(channelId);
        if(channelId == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. Id=" + channelId);
        }
        return channel;
    }

    @Override
    public List<Channel> findAll(){
        return new ArrayList<>(load().values());
    }
    @Override
    public Channel update(UUID ChannelId, ChannelType type, String channelName, String description){
        Map<UUID, Channel> data = load();
        Channel channel = data.get(ChannelId);
        if(channel == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id="+ChannelId);
        }
        channel.update(type, channelName, description);
        save(data);
        return channel;

    }
    @Override
    public void delete(UUID ChannelId){
        Map<UUID, Channel> data = load();
        if (data.remove(ChannelId) == null) {
            throw new IllegalArgumentException("채널를 찾을 수 없습니다. id=" + ChannelId);
        }
        data.remove(ChannelId);
        save(data);
    }


}
