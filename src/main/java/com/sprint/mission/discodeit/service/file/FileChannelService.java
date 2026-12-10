/*
 * [로직 분리 분석]
 * - update(): 사용자 조회 및 데이터 저장은 '저장 로직', 존재 여부 검증 및 필드 수정은 '비즈니스 로직'으로 구분
 * - delete(): ID로 대상을 찾고 삭제 반영하는 부분은 '저장 로직', 삭제 전 존재 확인은 '비즈니스 로직'
 */

package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class FileChannelService implements ChannelService {
    private final Path filePath = Path.of("file-data", "channels.ser");

    @SuppressWarnings("unchecked")
    private Map<UUID, Channel> load() {
        if(!Files.exists(filePath)){
            return new HashMap<>();
        }

        try(ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath.toFile()))){
            if (!(in.readObject() instanceof Map<?, ?> rawMap)) {
                throw new IllegalStateException("잘못된 파일 형식입니다.");
            }
            return rawMap.entrySet().stream()
                    .filter(e -> e.getKey() instanceof UUID && e.getValue() instanceof Channel)
                    .collect(Collectors.toMap(e -> (UUID) e.getKey(), e -> (Channel) e.getValue()));

        } catch (IOException | ClassNotFoundException e){
            throw new RuntimeException("파일을 읽지 못했습니다: " + filePath, e);
        }
    }

    private void save(Map<UUID, Channel> data){
        try{
            Files.createDirectories(filePath.getParent());
            try(ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))){
                out.writeObject(data);
            }
        } catch (IOException e){
            throw new RuntimeException("파일에 쓰지 못했습니다: " + filePath, e);
        }
    }

    @Override
    public Channel create(ChannelType type, String name, String description) {
        Map<UUID, Channel> data = load();
        Channel channel = new Channel(type, name, description);
        data.put(channel.getId(), channel);
        save(data);
        return channel;
    }

    @Override
    public Channel find(UUID channelId){
        Channel channel = load().get(channelId);
        if(channel == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        return channel;
    }

    @Override
    public List<Channel> findAll(){
        return new ArrayList<>(load().values());
    }

    @Override
    public Channel update(UUID channelId, ChannelType type, String name, String description){
        Map<UUID, Channel> data = load();
        Channel channel = data.get(channelId);
        if(channel == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        channel.update(type, name, description);
        save(data);
        return channel;
    }

    @Override
    public void delete(UUID channelId){
        Map<UUID, Channel> data = load();
        if(data.remove(channelId) == null){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        save(data);
    }
}
