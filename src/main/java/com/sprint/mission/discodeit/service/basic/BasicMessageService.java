package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.List;
import java.util.UUID;

public class BasicMessageService implements MessageService {

    MessageRepository messageRepository;
    ChannelRepository channelRepository;
    UserRepository userRepository;

    public BasicMessageService(MessageRepository messageRepository, ChannelRepository channelRepository,
                               UserRepository userRepository){
        this.messageRepository = messageRepository;
        this.channelRepository = channelRepository;
        this.userRepository = userRepository;
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        try{
            if (!(channelRepository.existsById(channelId) || userRepository.existsById(authorId))){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e){
            System.out.println("메시지 생성 실패: "+e.getMessage());
            return null;
        }
        Message message = new Message(content, channelId, authorId);
        messageRepository.save(message);

        return message;
    }

    @Override
    public Message find(UUID messageId) {

        Message message = messageRepository.findById(messageId);
        try{
            if (message == null){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e){
            System.out.println("메시지 조회 실패: "+e);
            return null;
        }
        return message;
    }

    @Override
    public List<Message> findAll() {
        return messageRepository.findAll();
    }

    @Override
    public Message update(UUID messageId, String content, UUID channelId) {
        Message message = find(messageId);
        try{
            if (message == null || !channelRepository.existsById(channelId)){
                throw new IllegalArgumentException("메시지 수정 실패: " + messageId);
            }
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return null;
        }
        message.setContent(content);
        message.setChannelId(channelId);
        messageRepository.save(message);
        return message;
    }

    @Override
    public void delete(UUID messageId) {
        messageRepository.deleteById(messageId);
    }
}
