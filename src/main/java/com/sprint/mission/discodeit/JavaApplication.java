package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;

import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;

import com.sprint.mission.discodeit.service.jcf.JCFUserService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;

public class JavaApplication {
    public static void main(String[] args) {
        //User
        System.out.println("===== [User] =====");
        UserService userService = new JCFUserService();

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
        ChannelService channelService = new JCFChannelService();

        Channel channel1 = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널");
        Channel channel2 = channelService.create(ChannelType.PRIVATE, "random", "잡담 채널");

        System.out.println("단건 조회: " + channelService.read(channel1.getId()));
        System.out.println("다건 조회: " + channelService.readAll());

        channelService.update(channel1.getId(), "general-updated", "수정된 공지 채널");
        System.out.println("수정 후: " + channelService.read(channel1.getId()));

        channelService.delete(channel2.getId());
        System.out.println("삭제 후: " + channelService.readAll().size() + "개");
        try {
            channelService.read(channel2.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }
}