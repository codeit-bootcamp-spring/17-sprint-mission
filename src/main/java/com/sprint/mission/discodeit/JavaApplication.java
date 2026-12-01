package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;

// Service Interface
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;

//1차 미션 JCFService
import com.sprint.mission.discodeit.service.jcf.JCFUserService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;
import com.sprint.mission.discodeit.service.jcf.JCFMessageService;

//2차 미션 FileService
import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;

//RepositoryInterface
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;

//JCFRepository
import com.sprint.mission.discodeit.repository.jcf.JCFUserRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFChannelRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFMessageRepository;

//FileRepository
import com.sprint.mission.discodeit.repository.file.FileUserRepository;
import com.sprint.mission.discodeit.repository.file.FileChannelRepository;
import com.sprint.mission.discodeit.repository.file.FileMessageRepository;

//BasicService
import com.sprint.mission.discodeit.service.basic.BasicUserService;
import com.sprint.mission.discodeit.service.basic.BasicChannelService;
import com.sprint.mission.discodeit.service.basic.BasicMessageService;

import java.util.UUID;

public class JavaApplication {

    static User setupUser(UserService userService) {
        User user = userService.create("woody", "woody@codeit.com", "woody1234");
        return user;
    }

    static Channel setupChannel(ChannelService channelService) {
        Channel channel = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널 입니다.");
        return channel;
    }

    static void messageCreateTest(MessageService messageService, Channel channel, User author) {
        Message message = messageService.create("안녕하세요", channel.getId(), author.getId());
        System.out.println("메세지 생성: " + message.getId());
    }

    public static void main(String[] args) {

        //1차 미션. JCFService
        /*
        UserService userService = new JCFUserService();
        ChannelService channelService = new JCFChannelService();
        MessageService messageService = new JCFMessageService(userService, channelService);
        */

        //2차 미션. FileService (영속성 남는거 체크완료)
        /*
        UserService userService = new FileUserService();
        ChannelService channelService = new FileChannelService();
        MessageService messageService = new FileMessageService(userService, channelService);
        */


        //심화 BasicService, JCFRepository (테스트 완료)
        /*
        UserRepository userRepository = new JCFUserRepository();
        ChannelRepository channelRepository = new JCFChannelRepository();
        MessageRepository messageRepository = new JCFMessageRepository();

        UserService userService = new BasicUserService(userRepository);
        ChannelService channelService  = new BasicChannelService(channelRepository);
        MessageService messageService = new BasicMessageService(messageRepository, userRepository, channelRepository);
        */

        //심화 BasicService, FileRepository
        UserRepository userRepository = new FileUserRepository();
        ChannelRepository channelRepository = new FileChannelRepository();
        MessageRepository messageRepository = new FileMessageRepository();

        UserService userService = new BasicUserService(userRepository);
        ChannelService channelService = new BasicChannelService(channelRepository);
        MessageService messageService = new BasicMessageService(messageRepository, userRepository, channelRepository);


        //영속성 테스트
        //실행 전 데이터 조회
        System.out.println("\n==== 기존 저장 데이터 ====");

        System.out.println("사용자: " + userService.findAll().size() + "명");
        userService.findAll().forEach(System.out::println);

        System.out.println("채널: " + channelService.findAll().size() + "개");
        channelService.findAll().forEach(System.out::println);

        System.out.println("메세지: " + messageService.findAll().size()+ "개");
        messageService.findAll().forEach(System.out::println);


        //1. 등록
        System.out.println("==== UserService 테스트====");
        User woody = userService.create("woody","woody@codeit.com", "woody1234");
        User buzz = userService.create("buzz","buzz@codeit.com","buzz1234");
        //2. 조회
        System.out.println("단건 조회: " + userService.find(woody.getId()));
        System.out.println("다건 조회: " + userService.findAll().size() + "명");
        //3. 업데이트
        userService.update(woody.getId(),"woody2", "woody2@codeit.com", "pass123");
        System.out.println("수정 후: " + userService.find(woody.getId()));

        // ChannelService 테스트
        System.out.println("\n==== ChannelService 테스트 =====");

        //등록
        Channel notice = channelService.create(ChannelType.PUBLIC,"공지", "공지 채널이에요");
        Channel privateChannel = channelService.create(ChannelType.PRIVATE,"비공개", "비공개 채널입니다.");

        // 조회
        System.out.println("단건 조회: " +channelService.find(notice.getId()));
        System.out.println("다건 조회: " +channelService.findAll().size()+"개");

        //수정
        channelService.update(notice.getId(),ChannelType.PUBLIC,"공지사항", "공지사항을 확인하세요.");
        System.out.println("수정 후: " + channelService.find(notice.getId()));

        //MessageService 테스트
        System.out.println("\n==== MessageService 테스트 ====");
        //등록
        Message hello = messageService.create("안녕하세요",notice.getId(),woody.getId());
        Message bye = messageService.create("잘있어요", notice.getId(),buzz.getId());
        //조회
        System.out.println("단건 조회: " + messageService.find(hello.getId()));
        System.out.println("전체 조회: " + messageService.findAll().size()+"개");
        //수정
        messageService.update(hello.getId(),"안녕,수정된 메세지입니다.");
        System.out.println("수정 후:" + messageService.find(hello.getId()));

        //심화 요구사항
        System.out.println("\n==== 메세지 생성 검증 ====");

        try{
            messageService.create("잘못된 사용자",notice.getId(),UUID.randomUUID());
        } catch (IllegalArgumentException e) {
            System.out.println("사용자 검증: " + e.getMessage());
        }

        try{
            messageService.create("잘못된 채널", UUID.randomUUID(),woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("채널 검증: " + e.getMessage());
        }

        // 삭제 테스트
        System.out.println("\n==== 삭제 테스트 ====");
        //Message 삭제
        messageService.delete(hello.getId());
        messageService.delete(bye.getId());
        System.out.println("메세지 삭제 후: " + messageService.findAll().size()+"개");
        try {
            messageService.find(hello.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("메세지 삭제 확인: " + e.getMessage());
        }
        //Channel 삭제
        channelService.delete(notice.getId());
        System.out.println("채널 삭제 후: " + channelService.findAll().size()+"개");
        try {
            channelService.find(notice.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("채널 삭제 확인: " + e.getMessage());
        }
        //User 삭제
        userService.delete(woody.getId());
        System.out.println("삭제 후: " + userService.findAll().size()+"명");
        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
        //BasicService 테스트
        System.out.println("\n====  BasicService 테스트 ====");

        User user = setupUser(userService);
        Channel channel = setupChannel(channelService);
        messageCreateTest(messageService, channel, user);

        //영속성 테스트 종료 전 저장 데이터 조회
        System.out.println("\n===== 종료 전 저장 데이터 ====");

        System.out.println("사용자: " + userService.findAll().size() + "명");
        userService.findAll().forEach(System.out::println);
        System.out.println("채널: " + channelService.findAll().size() + "개");
        channelService.findAll().forEach(System.out::println);
        System.out.println("메세지: " + messageService.findAll().size() + "개");
        messageService.findAll().forEach(System.out::println);
    }
}
