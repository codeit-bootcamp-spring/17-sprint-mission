package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.file.FileChannelRepository;
import com.sprint.mission.discodeit.repository.file.FileMessageRepository;
import com.sprint.mission.discodeit.repository.file.FileUserRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFChannelRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFMessageRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFUserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.basic.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import java.util.List;
import java.util.Optional;

@SpringBootApplication
public class DiscodeitApplication {
    static UserDto setupUser(UserService userService, UserCreateRequest request) {
        UserDto user = userService.create(new UserCreateRequest(request.name(), request.email(), request.password()));
        return user;
    }

    static UserDto setupUser(UserService userService, UserCreateRequest request, BinaryContentCreateRequest binaryContent) {
        UserDto user = userService.create(new UserCreateRequest(request.name(), request.email(), request.password()), binaryContent);
        return user;
    }


    static ChannelDto setupPublicChannel(ChannelService channelService, PublicChannelCreateRequest request) {
        ChannelDto channel = channelService.createPublic(request);
        return channel;
    }

    static ChannelDto setupPrivateChannel(ChannelService channelService, PrivateChannelCreateRequest request) {
        ChannelDto channel = channelService.createPrivate(request);
        return channel;
    }

    static MessageDto setupMessage(MessageService messageService, MessageCreateRequest request) {
        MessageDto message = messageService.create(request);

        return message;
    }


    public static void main(String[] args) {
        ConfigurableApplicationContext context =  SpringApplication.run(DiscodeitApplication.class, args);



        // 유저서비스 인스턴스 생성
        BasicUserService userService = context.getBean(BasicUserService.class);

        // 유저 스테이터스 서비스 생성
        BasicUserStatusService userStatusService = context.getBean(BasicUserStatusService.class);

        // BinaryContent 서비스 생성
        BasicBinaryContentService binaryContentService = context.getBean(BasicBinaryContentService.class);


        // maru3374라는 유저1 생성
        // ch0318라는 유저2 생성



        byte[] fakeImage = "fake-image-bytes".getBytes();

        UserDto u1 = setupUser(userService, new UserCreateRequest("maru3374", "nice2560@naver.com","1234"));
        UserDto u2 = setupUser(userService, new UserCreateRequest("ch0318", "love6786@gmail.com", "5678"));

        // 가짜 프로필을 유저3에게 추가
        UserDto u3 = setupUser(userService, new UserCreateRequest("jiwoo4679", "like3345@naver.com", "6574"),
                new BinaryContentCreateRequest("profile.png", fakeImage));


        // 모든 유저 조회
        System.out.println(userService.findByAll());

        // 유저1의 이름을 messi8796로 수정
        userService.update(u1.id(),new UserCreateRequest("messi8796", "nice2560@naver.com", "1234"), Optional.empty());

        // 유저1의 아이디로 어떤 이름을 가지고 있는지 확인
        System.out.println(userService.find(u1.id()));   // ch0318

        // 유저2를 삭제
        userService.delete(u2.id());

        // 유저 스테이터스 조회
        System.out.println(userStatusService.findAll());

        // 모든 유저 조회
        System.out.println(userService.findByAll());



        //---------------------------------------------------------------------------------------------
        System.out.println();
        System.out.println();
        System.out.println("---------------------채널 테스트------------------------------");


        // 채널서비스 인스턴스 생성
        BasicChannelService channelService = context.getBean(BasicChannelService.class);

        // ReadStatus 서비스 생성
        BasicReadStatusService readStatusService = context.getBean(BasicReadStatusService.class);

        // 채널타입 PUBLIC이고 채널이름은 codeit인 채널1 생성
        ChannelDto ch1 = setupPublicChannel(channelService,new PublicChannelCreateRequest("codeit", null));

        ChannelDto ch2 = setupPublicChannel(channelService,new PublicChannelCreateRequest("myChannel", null));


        ChannelDto ch3 = setupPrivateChannel(channelService,new PrivateChannelCreateRequest(List.of(u1.id())));



        // 모든 채널 조회
        System.out.println(channelService.findAllByUserId(u1.id()));
        System.out.println(channelService.find(ch1.id()));

        // 채널2의 이름을 mymyChannel로 수정
        channelService.update(ch2.id(), new PublicChannelCreateRequest("mymyChannel", null));


        // 채널1 삭제
        channelService.delete(ch1.id());

        // 모든 채널 조회

        System.out.println(channelService.find(ch2.id()));
        System.out.println(channelService.find(ch2.id()).channelName());
        System.out.println(channelService.find(ch3.id()));


        // 유저1 (messi8796)의 ReadStatus 조회
        System.out.println(readStatusService.findAllByUserId(u1.id()));

        //---------------------------------------------------------------------------------------------

        System.out.println();
        System.out.println();
        System.out.println("---------------------메시지 테스트------------------------------");

        // 메시지서비스 인스턴스 생성
        BasicMessageService messageService = context.getBean(BasicMessageService.class);

        // 채널2에 유저1이 작성한 메시지 1 생성
        // 채널2에 유저1이 작성한 메시지 2 생성
        MessageDto message1 =  setupMessage(messageService, new MessageCreateRequest("안녕하세요", u1.id(), ch2.id()));
        MessageDto message2 = setupMessage(messageService,  new MessageCreateRequest("반갑습니다", u1.id(), ch2.id()));

        // 채널2에서 있던 메시지들 찾기
        System.out.println(messageService.findByChannel(ch2.id()));

        // 메시지1 수정과 메시지2를 삭제
        messageService.update(message1.id(), new MessageCreateRequest("재밌습니다", u1.id(), ch2.id()));
        messageService.delete(message2.id());

        // 채널2에서 있던 메시지들 찾기
        System.out.println(messageService.findByChannel(ch2.id()));


        System.out.println(messageService.findByUser(u1.id()));
    }

}
