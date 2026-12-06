package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;

import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFUserRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFChannelRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFMessageRepository;

import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.basic.BasicUserService;
import com.sprint.mission.discodeit.service.basic.BasicChannelService;
import com.sprint.mission.discodeit.service.basic.BasicMessageService;

import java.io.FileNotFoundException;

public class JavaApplication {
    static User setupUser(UserService userService) throws FileNotFoundException {
        User alice = userService.create("alice", "alice@example.com", "woody1234");
        User woody = userService.create("woody", "woody@codeit.com", "woody1234");
        return woody;
    }

    static Channel setupChannel(ChannelService channelService) {
        Channel channel = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널");
        Channel channel2 = channelService.create(ChannelType.PRIVATE, "random", "잡담 채널");
        return channel;
    }

    static Message messageCreateTest(Channel channel, User author, MessageService messageService) {
        //create 순서: authorId, channelId, content
        Message message = messageService.create(channel.getId(), author.getId(), "안녕하세요!");
        Message message2 = messageService.create(channel.getId(), author.getId(), "반갑습니다.");
        return message;
    }

    static void userCrudTest(UserService userService, User user) {
        System.out.println("===== [User] =====");
        System.out.println("단건 조회: " + userService.find(user.getId()));
        System.out.println("다건 조회: " + userService.findAll().size() + "명");

        userService.update(user.getId(), "woody2", "woody2@codeit.com", "newPassword");
        System.out.println("수정 후: " + userService.find(user.getId()));

        userService.delete(user.getId());
        System.out.println("삭제 후: " + userService.findAll().size() + "명");
        try {
            userService.find(user.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }

    static void channelCrudTest(ChannelService channelService, Channel channel) {
        System.out.println("===== [Channel] =====");
        System.out.println("단건 조회: " + channelService.find(channel.getId()));
        System.out.println("다건 조회: " + channelService.findAll());

        channelService.update(channel.getId(), "공지-수정", "수정된 공지 채널");
        System.out.println("수정 후: " + channelService.find(channel.getId()));

        channelService.delete(channel.getId());
        System.out.println("삭제 후: " + channelService.findAll().size() + "개");
        try {
            channelService.find(channel.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }

    static void messageCrudTest(MessageService messageService, Message message) {
        System.out.println("===== [Message] =====");
        System.out.println("단건 조회: " + messageService.find(message.getId()));
        System.out.println("다건 조회: " + messageService.findAll());

        messageService.update(message.getId(), "수정된 메시지입니다.");
        System.out.println("수정 후: " + messageService.find(message.getId()));

        messageService.delete(message.getId());
        System.out.println("삭제 후: " + messageService.findAll().size() + "개");
        try {
            messageService.find(message.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        UserRepository userRepository = new JCFUserRepository();
        ChannelRepository channelRepository = new JCFChannelRepository();
        MessageRepository messageRepository = new JCFMessageRepository();

        UserService userService = new BasicUserService(userRepository);
        ChannelService channelService = new BasicChannelService(channelRepository);
        MessageService messageService = new BasicMessageService(messageRepository, userRepository, channelRepository);

        try {
            User user = setupUser(userService);
            Channel channel = setupChannel(channelService);
            Message message = messageCreateTest(channel, user, messageService);

            messageCrudTest(messageService, message);
            channelCrudTest(channelService, channel);
            userCrudTest(userService, user);

        } catch (Exception e) {
            System.out.println("에러: " + e.getMessage());
        }
    }
}