package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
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

import java.util.UUID;

public class JavaApplication {

    public static void main(String[] args){
        // User Repository 초기화
        UserRepository jcfUserRepository = new JCFUserRepository();
        UserRepository fileUserRepository = new FileUserRepository();
        // User 서비스 초기화
        UserService jcfUserService = new BasicUserService(jcfUserRepository);
        UserService fileUserService = new BasicUserService(fileUserRepository);

        // Channel Repository 초기화
        ChannelRepository jcfChannelRepository = new JCFChannelRepository();
        ChannelRepository fileChannelRepository = new FileChannelRepository();
        // Channel 서비스 초기화
        ChannelService jcfChannelService = new BasicChannelService(jcfChannelRepository);
        ChannelService fileChannelService = new BasicChannelService(fileChannelRepository);

        // Message Repository 초기화
        MessageRepository jcfMessageRepository = new JCFMessageRepository();
        MessageRepository fileMessageRepository = new FileMessageRepository();
        // Message 서비스 초기화
        MessageService jcfMessageService = new BasicMessageService(jcfMessageRepository, jcfChannelRepository, jcfUserRepository);
        MessageService fileMessageService = new BasicMessageService(fileMessageRepository, fileChannelRepository, fileUserRepository);

//        // 셋업
//        User user = setupUser(userService);
//        Channel channel = setupChannel(channelService);
//        // 테스트
//        messageCreateTest(messageService, channel, user);

        User woodyUser = jcfUserService.create("woody", "woody@codeit.com", "1234");
        User buzzUser = fileUserService.create("buzz", "buzz@codeit.com", "1234");

        Channel woodyChannel = jcfChannelService.create(ChannelType.PRIVATE, "woodyChannel", "woody!");
        Channel buzzChannel = fileChannelService.create(ChannelType.PRIVATE, "woodyChannel", "woody!");

//        Message woodyMessage = jcfMessageService.create("woodyMessage", woodyChannel.getId(), woodyUser.getId());
//        Message buzzMessage = fileMessageService.create("buzzMessage", buzzChannel.getId(), buzzUser.getId());

//        jcfMessageService.update(woodyMessage.getId(), "woodyMessage2", woodyChannel.getId());
//        fileMessageService.update(buzzMessage.getId(), "buzzMessage2", buzzChannel.getId());
        fileChannelService.delete(UUID.randomUUID());
        System.out.println(jcfUserService.findAll());
        System.out.println(fileChannelService.findAll());



    }

}
