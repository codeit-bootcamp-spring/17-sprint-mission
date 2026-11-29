package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.List;
import java.util.UUID;

public class BasicMessageService implements MessageService {

    MessageRepository messageRepository;
    BasicChannelService basicChannelService;
    BasicUserService basicUserService;

    public BasicMessageService(MessageRepository messageRepository, BasicChannelService basicChannelService,
                               BasicUserService basicUserService){
        this.messageRepository = messageRepository;
        this.basicChannelService = basicChannelService;
        this.basicUserService = basicUserService;
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        try{
            if (basicChannelService.find(channelId) == null || basicUserService.find(authorId) == null){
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
            if (message == null || basicChannelService.find(channelId) == null){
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
