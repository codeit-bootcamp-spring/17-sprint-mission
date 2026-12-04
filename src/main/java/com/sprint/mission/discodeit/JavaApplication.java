package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;

import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;

import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;

import java.io.FileNotFoundException;

public class JavaApplication {
    public static void main(String[] args) throws FileNotFoundException {
        //User
        System.out.println("===== [User] =====");
        UserService userService = new FileUserService();

        User alice = userService.create("alice", "alice@example.com", "woody1234");
        User woody = userService.create("woody", "woody@codeit.com", "woody1234");
        userService.create("buzz", "buzz@codeit.com", "buzz1234");

        System.out.println("단건 조회: " + userService.find(woody.getId()));
        System.out.println("다건 조회: " + userService.findAll().size() + "명");

        userService.update(woody.getId(), "woody2", "woody@codeit.com", "newpass");
        System.out.println("수정 후: " + userService.find(woody.getId()));

        userService.delete(woody.getId());
        System.out.println("삭제 후: " + userService.findAll().size() + "명");
        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }

        //Channel
        System.out.println("===== [Channel] =====");
        ChannelService channelService = new FileChannelService();

        Channel channel1 = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널");
        Channel channel2 = channelService.create(ChannelType.PRIVATE, "random", "잡담 채널");

        System.out.println("단건 조회: " + channelService.find(channel1.getId()));
        System.out.println("다건 조회: " + channelService.findAll());

        channelService.update(channel1.getId(), "general-updated", "수정된 공지 채널");
        System.out.println("수정 후: " + channelService.find(channel1.getId()));

        channelService.delete(channel2.getId());
        System.out.println("삭제 후: " + channelService.findAll().size() + "개");
        try {
            channelService.find(channel2.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }

        //Message
        System.out.println("===== [Message] =====");
        MessageService messageService = new FileMessageService(userService, channelService);

        //create 순서: authorId, channelId, content
        Message message1 = messageService.create(alice.getId(), channel1.getId(), "안녕하세요!");
        Message message2 = messageService.create(alice.getId(), channel1.getId(), "반갑습니다.");

        System.out.println("단건 조회: " + messageService.find(message1.getId()));
        System.out.println("다건 조회: " + messageService.findAll());

        messageService.update(message1.getId(), "수정된 공지 채널");
        System.out.println("수정 후: " + messageService.find(message1.getId()));

        messageService.delete(message2.getId());
        System.out.println("삭제 후: " + messageService.findAll().size() + "개");
        try {
            messageService.find(message2.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }
}