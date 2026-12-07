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

import java.util.UUID;

public class JavaApplication {

    static User setupUser(UserService userService) {
        User user = userService.create("woody", "woody@codeit.com", "woody1234");
        return user;
    }

    static Channel setupChannel(ChannelService channelService) {
        Channel channel = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널입니다.");
        return channel;
    }

    static void messageCreateTest(MessageService messageService, Channel channel, User author) {
        Message message = messageService.create("안녕하세요.", channel.getId(), author.getId());
        System.out.println("메시지 생성: " + message.getId());
    }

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

        // JCF 셋업
        try{
            User userJCF = setupUser(jcfUserService);
            Channel channelJCF = setupChannel(jcfChannelService);
            // JCF 테스트
            messageCreateTest(jcfMessageService, channelJCF, userJCF);

            // File 셋업
            User userFile = setupUser(fileUserService);
            Channel channelFile = setupChannel(fileChannelService);
            // JCF 테스트
            messageCreateTest(fileMessageService, channelFile, userFile);
        } catch (Exception e) {
            System.out.println("에러: " + e.getMessage());
        }
    }

}
