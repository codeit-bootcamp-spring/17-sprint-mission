package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;
import com.sprint.mission.discodeit.service.jcf.JCFMessageService;
import com.sprint.mission.discodeit.service.jcf.JCFUserService;

import java.util.UUID;

public class JavaApplication {
    public static void main(String[] args) {
        UserService userService = new JCFUserService();
        ChannelService channelService = new JCFChannelService();
        MessageService messageService = new JCFMessageService(userService, channelService);


        // 1. 등록
        User woody = userService.create("woody", "woody@codeit.com", "woody1234");
        userService.create("buzz", "buzz@codeit.com", "buzz1234");
        User mr_potato = userService.create("mr_potato", "mr_potato@codeit.com", "mr_potato1234");

        // 2. 조회(단건, 다건)
        System.out.println("단건 조회: " + userService.find(woody.getId()));
        System.out.println("다건 조회: " + userService.findAll().size() + "명");

        // 3. 수정 후 다시 조회
        userService.update(woody.getId(), "woody2", "woody@codeit.com", "newpass");
        System.out.println("수정 후: " + userService.find(woody.getId()));

        // 4. 삭제 후 조회로 확인
        userService.delete(woody.getId());
        System.out.println("삭제 후: " + userService.findAll().size() + "명");
        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
        // 5. 채널 등록
        Channel firstChannel = channelService.create(ChannelType.PRIVATE, "firstC", "첫번째로 생성된 채널입니다.");
        Channel secondChannel = channelService.create(ChannelType.PRIVATE, "secondC", "두번째로 생성된 채널입니다.");
        // 6. 메세지 생성
        Message firstMessage = messageService.create(firstChannel.getId(), mr_potato.getId(), "안녕!");
        Message secondMessage = messageService.create(firstChannel.getId(), mr_potato.getId(), "나는 포테이토야!");
        System.out.println("메세지 1건 조회: " + messageService.find(firstMessage.getId()));
        System.out.println("메세지 다건 조회: " + messageService.findAll());

        // 7. 존재하지않는 사용자, 채널 예외 테스트
        //7-1 사용자 존재X, 채널 존재O
        try {
            Message exceptionMessage = messageService.create(firstChannel.getId(), UUID.randomUUID(), "사용자 존재X, 채널 존재O");

        System.out.println("예외가 발생하지 않음");
            } catch (IllegalArgumentException e){
            System.out.println("테스트 성공: " + e.getMessage());

        }
        //7-2 사용자 존재O, 채널 존재X
        try {
            Message exceptionMessage = messageService.create(UUID.randomUUID(), mr_potato.getId(),"사용자 존재O, 채널 존재X");

            System.out.println("예외가 발생하지 않음");
        } catch (IllegalArgumentException e){
            System.out.println("테스트 성공: " + e.getMessage());

        }


    }
}