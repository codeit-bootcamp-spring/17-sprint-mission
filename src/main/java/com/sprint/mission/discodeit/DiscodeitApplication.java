package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.dto.UserCreateRequest;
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
import com.sprint.mission.discodeit.service.basic.BasicChannelService;
import com.sprint.mission.discodeit.service.basic.BasicMessageService;
import com.sprint.mission.discodeit.service.basic.BasicUserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class DiscodeitApplication {
    static User setupUser(UserService userService, UserCreateRequest request) {
        User user = userService.create(new UserCreateRequest(request.name(), request.email(), request.password()));
        return user;
    }


    static Channel setupChannel(ChannelService channelService, Channel.ChannelType channelType, String channelName) {
        Channel channel = channelService.create(channelType, channelName);
        return channel;
    }

    static Message setupMessage(MessageService messageService, Channel channel, User user, String text) {
        Message message = messageService.create(user.getId(), channel.getId(), text);

        return message;
    }


    public static void main(String[] args) {
        ConfigurableApplicationContext context =  SpringApplication.run(DiscodeitApplication.class, args);



        // 유저서비스 인스턴스 생성
        UserRepository userRepository = new FileUserRepository();
        BasicUserService userService = context.getBean(BasicUserService.class);

        // maru3374라는 유저1 생성
        // ch0318라는 유저2 생성


        User u1 = setupUser(userService, new UserCreateRequest("maru3374", "nice2560@naver.com","1234"));
        User u2 = setupUser(userService, new UserCreateRequest("ch0318", "love6786@gmail.com", "5678"));


        // 모든 유저 조회
        System.out.println(userService.findByAll());

        // 유저1의 이름을 messi8796로 수정
        userService.update(u1.getId(), "messi8796");

        // 유저1의 아이디로 어떤 이름을 가지고 있는지 확인
        System.out.println(userService.findById(u1.getId()).getUserName());   // ch0318

        // 유저2를 삭제
        userService.delete(u2.getId());

        // 모든 유저 조회
        System.out.println(userService.findByAll());

        //---------------------------------------------------------------------------------------------


        // 채널서비스 인스턴스 생성
        ChannelRepository channelRepository = new FileChannelRepository();
        BasicChannelService channelService = context.getBean(BasicChannelService.class);

        // 채널타입 PUBLIC이고 채널이름은 codeit인 채널1 생성
        // 채널타입 PRIVATE이고 채널이름은 myChannel인 채널2 생성
        Channel ch1 = setupChannel(channelService,Channel.ChannelType.PUBLIC, "codeit");

        Channel ch2 = setupChannel(channelService,Channel.ChannelType.PRIVATE, "myChannel");

        // 모든 채널 조회
        System.out.println(channelService.findByAll());

        // 채널2의 이름을 mymyChannel로 수정하고 채널타입을 PUBLIC으로 수정
        channelService.update(ch2.getId(), "mymyChannel", Channel.ChannelType.PUBLIC);


        // 채널1 삭제
        channelService.delete(ch1.getId());

        // 모든 채널 조회
        System.out.println(channelService.findByAll());


        //---------------------------------------------------------------------------------------------


        // 메시지서비스 인스턴스 생성
        MessageRepository messageRepository = new FileMessageRepository();
        BasicMessageService messageService = context.getBean(BasicMessageService.class);

        // 채널2에 유저1이 작성한 메시지 1 생성
        // 채널2에 유저1이 작성한 메시지 2 생성
        Message message1 =  setupMessage(messageService, ch2, u1, "안녕하세요");
        Message message2 = setupMessage(messageService, ch2, u1, "반갑습니다");

        // 채널2에서 있던 메시지들 찾기
        System.out.println(messageService.findByChannel(ch2.getId()));

        // 메시지1 수정과 메시지2를 삭제
        messageService.update(message1.getId(), "재밌습니다");
        messageService.delete(message2.getId());

        // 채널2에서 있던 메시지들 찾기
        System.out.println(messageService.findByChannel(ch2.getId()));
    }

}
