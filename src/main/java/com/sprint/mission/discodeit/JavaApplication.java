package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;

import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;

import com.sprint.mission.discodeit.repository.file.FileChannelRepository;
import com.sprint.mission.discodeit.repository.file.FileMessageRepository;
import com.sprint.mission.discodeit.repository.file.FileUserRepository;

import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;

import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;
import com.sprint.mission.discodeit.service.file.FileUserService;

import java.util.UUID;



public class JavaApplication {
    public static void main(String[] args) {
        UserService userService = new FileUserService();
        ChannelService channelService = new FileChannelService();
        MessageService messageService = new FileMessageService(userService, channelService);

        UserRepository userRepository =new FileUserRepository();
        ChannelRepository channelRepository = new FileChannelRepository();
        MessageRepository messageRepository = new FileMessageRepository();



        System.out.println("===========  사용자 CRUD  ===========");
        System.out.println("전체 유저 :" + userService.findAll());



        System.out.println("===========  채널 CRUD  ===========");

        System.out.println(channelService.findAll());

        System.out.println("==========  메시지 CRUD  ==========");

        UUID channelId = channelService.findAll().stream()
                .filter(c -> "F1".equals(c.getName()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("채널을 찾을 수 없습니다"))
                .getId();


        UUID authorId = userService.findAll().stream()
                .filter(u -> "lec".equals(u.getUserName()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다"))
                .getId();


        System.out.println(messageService.findAll());


//        //심화!
//        //존재 하는 채널과 사용자의 메시지를 조회
//        Message mg2 = messageService.create("내 채널이 존재 하나요?", lions.getId(), ham.getId());
//
//        System.out.println("조회: " + messageService.find(mg2.getId()));
//
//        try {
//            Message deletedF1mg = messageService.create("삭제된 채널 메시지", F1.getId(), ham.getId());
//            System.out.println("생성됨: " + deletedF1mg);
//        } catch (IllegalArgumentException e) {
//            System.out.println("예외 확인: " + e.getMessage());
//        }


    }

}