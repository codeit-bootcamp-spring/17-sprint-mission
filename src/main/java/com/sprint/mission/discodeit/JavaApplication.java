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
        // Repository 초기화
        UserRepository jcfUserRepository = new JCFUserRepository();
        UserRepository fileUserRepository = new FileUserRepository();
        ChannelRepository jcfChannelRepository = new JCFChannelRepository();
        ChannelRepository fileChannelRepository = new FileChannelRepository();
        //MessageRepository messageRepository = new JCFMessageRepository();

// 서비스 초기화
        UserService jcfUserService = new BasicUserService(jcfUserRepository);
        UserService fileUserService = new BasicUserService(fileUserRepository);
        ChannelService jcfChannelService = new BasicChannelService(jcfChannelRepository);
        ChannelService fileChannelService = new BasicChannelService(fileChannelRepository);
        //MessageService messageService = new BasicMessageService(messageRepository, channelRepository, userRepository);

////        // 셋업
////        User user = setupUser(userService);
////        Channel channel = setupChannel(channelService);
////        // 테스트
////        messageCreateTest(messageService, channel, user);

        Channel woody = jcfChannelService.create(ChannelType.PRIVATE, "woodyChannel", "woody@codeit.com" );
        Channel buzz = fileChannelService.create(ChannelType.PUBLIC, "buzzChannel", "buzz@codeit.com");

        try{
            jcfChannelService.update(woody.getId(), ChannelType.PUBLIC, "woodyChannel", "woody@codeit.com");
            fileChannelService.update(buzz.getId(), ChannelType.PRIVATE, "woodyChannel", "woody@codeit.com");

            System.out.println(jcfChannelService.find(woody.getId()));
            System.out.println(fileChannelService.find(buzz.getId()));
        } catch (IllegalArgumentException e){
            System.out.println(e.getMessage());
        }


    }

}
