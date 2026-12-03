package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;
import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.service.jcf.JCFUserService;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.jcf.JCFMessageService;

import java.lang.reflect.Member;
import java.util.UUID;

//import static java.util.UUID.fromString;

public class JavaApplication {
    public static void main(String[] args) {
        //UserService userService = new JCFUserService();
        UserService userService = new FileUserService();
        //ChannelService channelService = new JCFChannelService();
        ChannelService channelService = new FileChannelService();
        //MessageService messageService = new JCFMessageService(userService, channelService);
        MessageService messageService = new FileMessageService(userService, channelService);

        // 사용자 등록
        //User lec =userService.create("lec", "lec@codeit.com", "lec16");

       System.out.println(userService.findAll());



        //userService.create("ham", "ham@codeit.com", "ham44");

        // 조회
//        System.out.println("회원 조회: " + userService.find(lec.getId()));
//        System.out.println("전체 조회: " + userService.findAll().size() + "명");
//
//        // 수정 후 조회
//        userService.update(lec.getId(), "lec16", "lec@codeit.com", "newlec1");
//        System.out.println("수정 후: " + userService.find(lec.getId()));
//
//        // 삭제 후 조회
//        userService.delete(lec.getId());
//        System.out.println("삭제 후: " + userService.findAll().size() + "명");
//        try {
//            userService.find(lec.getId());
//        } catch (IllegalArgumentException e) {
//            System.out.println("삭제 확인: " + e.getMessage());
//        }
//
        System.out.println("===========  채널 CRUD  ===========");
//
//
//
        //Channel F1 = channelService.create("친목", "F1", "world Champion nor");
//        channelService.create("친목", "lions", "baseball");
//
//        System.out.println("채널 조회: " + channelService.find(F1.getId()));
        System.out.println(channelService.findAll());
//
//        channelService.update(F1.getId(), "친목", "F1", "world Champion ant");
//        System.out.println("수정 후: " + channelService.find(F1.getId()));
//
//        channelService.delete(F1.getId());
//        System.out.println("삭제 후: " + channelService.findAll().size() + "개");
//        try{
//            channelService.find(F1.getId());
//        } catch (IllegalArgumentException e) {
//            System.out.println("삭제 확인: " + e.getMessage());
//        }
//
        System.out.println("==========  메시지 CRUD  ==========");
//      저장소에서 User lec 와 Channel F1 꺼내기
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



//        Message mg = messageService.create("F1 두번째 메시지 테스트",
//                channelService.find(channelId).getId(),
//                userService.find(authorId).getId()
//                );
        System.out.println(messageService.findAll());

//
//        Message mg1 = messageService.create("hello", lions.getId(), ham.getId());
//        messageService.create("My name is ham", lions.getId(), ham.getId());
//
//        System.out.println("메시지 조회: " + messageService.find(mg1.getId()));
//        System.out.println("메시지 총 건수: " + messageService.findAll().size());
//
//        messageService.update(mg1.getId(), "hi");
//        System.out.println("수정후: " + messageService.find(mg1.getId()));
//
//        messageService.delete(mg1.getId());
//        System.out.println("삭제 후: " + messageService.findAll().size() + "개");
//        try{
//            messageService.find(mg1.getId());
//        } catch (IllegalArgumentException e) {
//            System.out.println("삭제 확인: " + e.getMessage());
//        }
//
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

        //생성 조회
        //Message mg3 = messageService.create("내 채널이 존재 하나요?", lions.getId(), ham.getId());


        //System.out.println("조회: " + messageService.find(mg3.getId()));



    }

}