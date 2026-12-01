package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFChannelRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFMessageRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFUserRepository;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.*;

public class JCFMessageService implements MessageService {

    JCFUserRepository jcfUserRepository;
    JCFChannelRepository jcfChannelRepository;
    JCFMessageRepository jcfMessageRepository = new JCFMessageRepository();

    public JCFMessageService(JCFUserRepository jcfUserRepository, JCFChannelRepository jcfChannelRepository){

        this.jcfUserRepository = jcfUserRepository;
        this.jcfChannelRepository = jcfChannelRepository;
    }

    @Override
    public Message create(String content, UUID channelId, UUID authorId) {
        try{
            if (jcfChannelRepository.data.get(channelId) == null){
                throw new IllegalArgumentException();
            }
            if (jcfUserRepository.data.get(authorId) == null){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("메시지 생성 실패: Channel id=" + channelId + ", User id=" + authorId);
        }
        Message message = new Message(content, channelId, authorId);
        jcfMessageRepository.data.put(message.getId(), message);

        return message;

    }

    @Override
    public Message find(UUID messageId) {

        Message message = jcfMessageRepository.data.get(messageId);
        try{
            if (message == null){
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("메시지 조회 실패: id=" + messageId);
        }
        return message;
    }

    @Override
    public List<Message> findAll() {

        return new ArrayList<>(jcfMessageRepository.data.values());
    }

    @Override
    public Message update(UUID messageId, String content, UUID channelId) {
        Message message = find(messageId);
        try{
            if (message == null){
                throw new IllegalArgumentException();
            }
            if (jcfChannelRepository.data.get(channelId) == null){
                throw new IllegalArgumentException();
            }
            message.update(content, channelId);
        } catch (IllegalArgumentException e){
            System.out.println("사용자 수정 실패: id=" + channelId);
        }
        return message;
    }

    @Override
    public void delete(UUID messageId) {
        Message message = jcfMessageRepository.data.get(messageId);
        try{
            if (!jcfMessageRepository.data.containsKey(messageId)){
                throw new IllegalArgumentException();
            }
        }
        catch (IllegalArgumentException e){
            System.out.println("메시지 삭제 실패: id=" + messageId);
        }
        jcfMessageRepository.data.remove(messageId);
    }
}
