package com.sprint.mission;


import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.file.FileChannelService;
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

        UserService userService = new FileUserService();

        User u1 = userService.create("woody");
        User u2 = userService.create("buzz");

        System.out.println(userService.findByAll());

        userService.update(u1.getUserId(), "woody2");
        System.out.println(userService.findById(u1.getUserId()).getUserName());   // woody2

        userService.delete(u2.getUserId());
        System.out.println(userService.findByAll());

        ChannelService channelService = new FileChannelService();

        Channel ch1 = channelService.create(Channel.ChannelType.PUBLIC,"codeit");

        Channel ch2 = channelService.create(Channel.ChannelType.PRIVATE, "myChannel");

        System.out.println(channelService.findByAll());

        channelService.update(ch2.getChannelId(), "mymyChannel", Channel.ChannelType.PUBLIC);

        channelService.delete(ch1.getChannelId());

        System.out.println(channelService.findByAll());



    }
}