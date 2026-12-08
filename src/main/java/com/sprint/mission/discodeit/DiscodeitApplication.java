package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class DiscodeitApplication {
    static User setupUser(UserService userService) {
        User user = userService.create("red");
        return user;
    }


    static Channel setupChannel(ChannelService channelService) {
        Channel channel = channelService.create(Channel.ChannelType.PUBLIC, "공지");
        return channel;
    }

    static Message setupMessage(MessageService messageService, Channel channel, User user) {
        Message message = messageService.create(user.getId(), channel.getId(), "안녕하세요");

        return message;
    }


    public static void main(String[] args) {
        SpringApplication.run(DiscodeitApplication.class, args);
    }

}
