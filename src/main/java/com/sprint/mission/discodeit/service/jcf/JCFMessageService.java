package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.repository.jcf.JCFMessageRepository;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.*;

public class JCFMessageService implements MessageService {

    JCFUserService userService;
    JCFChannelService channelService;
    JCFMessageRepository jcfMessageRepository;

    public JCFMessageService(JCFUserService userService, JCFChannelService channelService, JCFMessageRepository jcfMessageRepository){

        this.userService = userService;
        this.channelService = channelService;
        this.jcfMessageRepository = jcfMessageRepository;
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        if (channelService.find(channelId) == null || userService.find(authorId) == null){
            System.out.println("메시지 생성 실패: ");
            return null;
        }
        Message message = new Message(content, channelId, authorId);
        jcfMessageRepository.save(message);

        return message;
    }

    @Override
    public Message find(UUID messageId) {
        if (!jcfMessageRepository.existsById(messageId)) {
            System.out.println("메시지 조회 실패: id=" + messageId);
            return null;
        }
        Message message = jcfMessageRepository.findById(messageId);

        return message;
    }

    @Override
    public List<Message> findAll() {

        return jcfMessageRepository.findAll();
    }

    @Override
    public Message update(UUID messageId, String content, UUID channelId) {
        if (!jcfMessageRepository.existsById(messageId)){
            System.out.println("메시지 수정 실패: id=" + messageId);
            return null;
        }
        Message message = find(messageId);
        message.setContent(content);
        message.setChannelId(channelId);

        message = jcfMessageRepository.save(message);

        return message;
    }

    @Override
    public void delete(UUID messageId) {
        if (!jcfMessageRepository.existsById(messageId)){
            System.out.println("메시지 삭제 실패: id=" + messageId);
            return;
        }
        jcfMessageRepository.deleteById(messageId);
    }
}
