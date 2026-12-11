package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;

// Service Interface
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;

//RepositoryInterface
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;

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
    private record TestUsers(User woody, User buzz) {}
    private record TestMessages(Message hello, Message bye) {}

    //미션2
    static User setupUser(UserService userService) {
        return userService.create("woody","woody@codeit.com","woody1234");
    }

    static Channel setupChannel(ChannelService channelService) {
        return channelService.create(ChannelType.PUBLIC,"공지","공지 채널 입니다.");
    }

    static void messageCreateTest(MessageService messageService, Channel channel, User author) {
        Message message = messageService.create("안녕하세요", channel.getId(), author.getId());
        System.out.println("메세지 생성: " + message.getId());
    }
    //User CRU 테스트
    private static TestUsers userTest(UserService userService) {
        System.out.println("==== UserService 테스트 ====");
        User woody = userService.create("woody","woody@codeit.com","woody1234");
        User buzz = userService.create("buzz", "buzz@codeit.com","buzz1234");

        System.out.println("단건 조회: " + userService.find(woody.getId()));
        System.out.println("다건 조회: " + userService.findAll().size() + "명");

        userService.update(woody.getId(), "woody2", "woody2@codeit.com", "pass123");
        System.out.println("수정 후: " + userService.find(woody.getId()));

        return new TestUsers(woody,buzz);
    }

    //Channel CRU 테스트
    private static Channel channelTest(ChannelService channelService) {
        System.out.println("\n==== ChannelService 테스트 ====");
        Channel notice = channelService.create(ChannelType.PUBLIC,"공지", "공지 채널입니다.");
        channelService.create(ChannelType.PRIVATE, "비공개", "비공개 채널입니다.");

        System.out.println("단건 조회:" + channelService.find(notice.getId()));
        System.out.println("다건 조회:" + channelService.findAll().size() + "개");

        channelService.update(notice.getId(), ChannelType.PUBLIC,"공지사항", "공지사항을 확인하세요");
        System.out.println("수정 후:" + channelService.find(notice.getId()));

        return notice;
    }

    //Message CRU 테스트
    private static TestMessages messageTest(
            MessageService messageService, Channel notice, TestUsers users) {
        System.out.println("\n==== MessageService 테스트 ====");
        Message hello = messageService.create("안녕하세요", notice.getId(), users.woody.getId());
        Message bye = messageService.create("잘있어요", notice.getId(), users.buzz.getId());

        System.out.println("단건 조회: " + messageService.find(hello.getId()));
        System.out.println("다건 조회: " + messageService.findAll().size() +"개");

        messageService.update(hello.getId(), "안녕, 수정된 메세지입니다.");
        System.out.println("수정 후: " + messageService.find(hello.getId()));

        return new TestMessages(hello,bye);
    }

    // 메시지 생성 시 사용자 및 채널 검증
    private static void messageValidationTest(
            MessageService messageService, Channel notice, User woody) {
        System.out.println("\n==== 메세지 생성 검증 ====");
        try {
            messageService.create("잘못된 사용자", notice.getId(), UUID.randomUUID());
        } catch (IllegalArgumentException e) {
            System.out.println("사용자 검증: " + e.getMessage());
        }
        try {
            messageService.create("잘못된 채널", UUID.randomUUID(),woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("채널 검증: " +e.getMessage());
        }
    }

    //삭제 및 삭제 여부 확인
    private static void deleteTest(
            UserService userService,
            ChannelService channelService,
            MessageService messageService,
            User woody,
            Channel notice,
            TestMessages messages) {
        System.out.println("\n==== 삭제 테스트 ====");
        //Message 삭제
        messageService.delete(messages.hello().getId());
        messageService.delete(messages.bye().getId());
        System.out.println("메세지 삭제 후: " + messageService.findAll().size() +"개");

        try {
            messageService.find(messages.hello().getId());
        } catch (IllegalArgumentException e) {
            System.out.println("메세지 삭제 확인: " + e.getMessage());
        }
        // Channel 삭제
        channelService.delete(notice.getId());
        System.out.println("채널 삭제 후: " +channelService.findAll().size() + "개");

        try {
            channelService.find(notice.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("채널 삭제 확인:" + e.getMessage());
        }
        //User 삭제
        userService.delete(woody.getId());
        System.out.println("사용자 삭제 후: " + userService.findAll().size() + "명");
        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("사용자 삭제 확인: " + e.getMessage());
        }
    }
    // 저장된 데이터 확인 (실행 전 / 종료 전)
    private static void printStoredData(
            String title,
            UserService userService,
            ChannelService channelService,
            MessageService messageService) {
        System.out.println("\n==== " + title + " ====");

        System.out.println("사용자: " + userService.findAll().size() + "명");
        userService.findAll().forEach(System.out::println);

        System.out.println("채널: " + channelService.findAll().size() + "개");
        channelService.findAll().forEach(System.out::println);

        System.out.println("메세지: " + messageService.findAll().size() + "개");
        messageService.findAll().forEach(System.out::println);
    }

    public static void main(String[] args) {
        //Repository 초기화
        UserRepository userRepository = new FileUserRepository();
        ChannelRepository channelRepository = new FileChannelRepository();
        MessageRepository messageRepository = new FileMessageRepository();

        //BaicService 초기화
        UserService userService = new BasicUserService(userRepository);
        ChannelService channelService = new BasicChannelService(channelRepository);
        MessageService messageService = new BasicMessageService(messageRepository, userRepository, channelRepository);

        //실행 전 저장 데이터 확인
        printStoredData("기존 저장 데이터", userService,channelService,messageService);
        //도메인별 테스트
        TestUsers users = userTest(userService);
        Channel notice = channelTest(channelService);
        TestMessages messages = messageTest(messageService, notice, users);

        messageValidationTest(messageService, notice, users.woody());

        //미션2 영속성 확인
        System.out.println("\n==== BasicService 테스트 ====");
        User user = setupUser(userService);
        Channel channel = setupChannel(channelService);
        messageCreateTest(messageService, channel, user);
        //삭제
        deleteTest(userService, channelService, messageService,users.woody(), notice, messages);
        printStoredData("종료 전 저장 데이터", userService, channelService, messageService);
    }
}
