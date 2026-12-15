package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.List;
import java.util.Optional;



@SpringBootApplication
public class DiscodeitApplication {
	 static UserDto setupUser(UserService userService) {
		UserDto user = userService.create(new UserCreateRequest("woody","woody@codeit.com", "1234"), Optional.empty());
		return user;
	}
	static ChannelDto setupChannel(ChannelService channelService) {
		ChannelDto channel = channelService.createPublic(new PublicChannelCreateRequest("공지", "공지채널입니다"));
		return channel;
	}
	static void messageCreateTest(MessageService messageService, ChannelDto channel, UserDto author) {
		Message message = messageService.create(new MessageCreateRequest("Hello", channel.id(), author.id()), List.of());
		System.out.println("메시지 생성: " + message.getId()); //이 아이디는 메세지의 고유 아이디이다
	}

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(DiscodeitApplication.class, args);

		// 서비스 초기화 : new 대신 컨테이너에서  bean 꺼냄
		UserService userService = context.getBean(UserService.class);
		ChannelService channelService = context.getBean(ChannelService.class);
		MessageService messageService = context.getBean(MessageService.class);

		UserDto user = setupUser(userService);
		ChannelDto channel = setupChannel(channelService);
		messageCreateTest(messageService, channel, user);
	}
}
