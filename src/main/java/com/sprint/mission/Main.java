package com.sprint.mission;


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
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;
import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;
import com.sprint.mission.discodeit.service.jcf.JCFMessageService;
import com.sprint.mission.discodeit.service.jcf.JCFUserService;

import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
       /* JCFUserService userService = new JCFUserService();

        // 유저 CRUD

        User user1 = userService.create("marujk9828");
        User user2 = userService.create("kingkong13");

        System.out.println(user1.getUserName());

        System.out.println(userService.findByAll());

        userService.update(user1.getUserId(), "user3456");

        System.out.println(user1.getUserName());

        userService.delete(user1.getUserId());

        System.out.println(userService.findByAll());

        // 채널 CRUD

        JCFChannelService channelService = new JCFChannelService();

        Channel channel1 = channelService.create(Channel.ChannelType.DM, "channel1");
        Channel channel2 = channelService.create(Channel.ChannelType.PRIVATE, "channel2");

        System.out.println(channel1.getChannelName());

        System.out.println(channelService.findByAll());

        channelService.update(channel2.getChannelId(), "FunChannel", Channel.ChannelType.PUBLIC);

        System.out.println(channel2.getChannelName());

        channelService.delete(channel1.getChannelId());

        System.out.println(channelService.findByAll());

        // 메시지 CRUD

        JCFMessageService messageService = new JCFMessageService(userService, channelService);

        Message message1 = messageService.create(user2.getUserId(), channel2.getChannelId(), "Hello");

        System.out.println(messageService.findByChannel(channel2.getChannelId()));

        System.out.println(message1.getText());

        messageService.update(message1.getId(), "Bye");

        System.out.println(messageService.findByChannel(channel2.getChannelId()));

        messageService.delete(message1.getId());

        System.out.println(messageService.findByChannel(channel2.getChannelId()));
*/
        // 유저서비스 인스턴스 생성
        UserRepository userRepository = new JCFUserRepository();
        BasicUserService userService = new BasicUserService(userRepository);

        // woody라는 유저1 생성
        // buzz라는 유저2 생성
        User u1 = userService.create("woody");
        User u2 = userService.create("buzz");

        // 모든 유저 조회
        System.out.println(userService.findByAll());

        // 유저1의 이름을 woody2로 수정
        userService.update(u1.getUserId(), "woody2");

        // 유저1의아이디로 어떤 이름을 가지고 있는지 확인
        System.out.println(userService.findById(u1.getUserId()).getUserName());   // woody2

        // 유저2를 삭제
        userService.delete(u2.getUserId());

        // 모든 유저 조회
        System.out.println(userService.findByAll());


        ChannelRepository channelRepository = new JCFChannelRepository();
        // 채널서비스 인스턴스 생성
        BasicChannelService channelService = new BasicChannelService(channelRepository);

        // 채널타입 PUBLIC이고 채널이름은 codeit인 채널1 생성
        // 채널타입 PRIVATE이고 채널이름은 myChannel인 채널2 생성
        Channel ch1 = channelService.create(Channel.ChannelType.PUBLIC,"codeit");

        Channel ch2 = channelService.create(Channel.ChannelType.PRIVATE, "myChannel");

        // 모든 채널 조회
        System.out.println(channelService.findByAll());

        // 채널2의 이름을 mymyChannel로 수정하고 채널타입을 PUBLIC으로 수정
        channelService.update(ch2.getChannelId(), "mymyChannel", Channel.ChannelType.PUBLIC);

        // 채널1 삭제
        channelService.delete(ch1.getChannelId());

        // 모든 채널 조회
        System.out.println(channelService.findByAll());


        MessageRepository messageRepository = new JCFMessageRepository();
        // 메시지서비스 인스턴스 생성
        BasicMessageService messageService = new BasicMessageService(messageRepository, userService, channelService);

        // 채널2에 유저1이 작성한 메시지 1 생성
        // 채널2에 유저1이 작성한 메시지 2 생성
        Message message1 =  messageService.create(u1.getUserId(), ch2.getChannelId(), "nice!");
        Message message2 = messageService.create(u1.getUserId(), ch2.getChannelId(), "what");

        // 채널2에서 있던 메시지들 찾기
        messageService.findByChannel(ch2.getChannelId());

        // 메시지1 수정과 메시지2를 삭제
        messageService.update(message1.getId(), "wonderful");
        messageService.delete(message2.getId());

        // 채널2에서 있던 메시지들 찾기
        messageService.findByChannel(ch2.getChannelId());







    }
}