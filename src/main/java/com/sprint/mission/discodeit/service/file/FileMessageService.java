package com.sprint.mission.discodeit.service.file;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.file.FileChannelRepository;
import com.sprint.mission.discodeit.repository.file.FileMessageRepository;
import com.sprint.mission.discodeit.repository.file.FileUserRepository;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FileMessageService implements MessageService {

    FileUserRepository fileUserRepository;
    FileChannelRepository fileChannelRepository;
    FileMessageRepository fileMessageRepository = new FileMessageRepository();

    public FileMessageService(FileUserRepository fileUserRepository, FileChannelRepository fileChannelRepository) {
        this.fileUserRepository = fileUserRepository;
        this.fileChannelRepository = fileChannelRepository;
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        if (!fileChannelRepository.existsById(channelId)){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        if (!fileUserRepository.existsById(authorId)){
            throw new IllegalArgumentException("사용자를 찾을 수 없습니다. id=" + authorId);
        }
        Message message = new Message(content, channelId, authorId);
        return fileMessageRepository.save(message);
    }

    @Override
    public Message find(UUID messageId) {
        return fileMessageRepository.findById(messageId)
                .orElseThrow(() -> new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + messageId));
    }

    @Override
    public List<Message> findAll() {
        return new ArrayList<>(fileMessageRepository.load().values());
    }

    @Override
    public Message update(UUID messageId, String content, UUID channelId) {
        Message message = find(messageId);
        if (message == null){
            throw new IllegalArgumentException("메시지를 찾을 수 없습니다. id=" + messageId);
        }
        if (!fileChannelRepository.existsById(channelId)){
            throw new IllegalArgumentException("채널을 찾을 수 없습니다. id=" + channelId);
        }
        message.update(content, channelId);
        fileMessageRepository.save(message);

        return message;
    }

    @Override
    public void delete(UUID messageId) {
        if (!fileMessageRepository.existsById(messageId)){
            throw new IllegalArgumentException("메시지 삭제 실패: id=" + messageId);
        }
        fileMessageRepository.deleteById(messageId);
    }
}
