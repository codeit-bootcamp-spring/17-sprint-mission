package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.MessageCreateRequest;
import com.sprint.mission.discodeit.dto.MessageDto;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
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
		UserDto user = userService.create(new UserCreateRequest("woody", "woody@codeit.com", "woody1234"), Optional.empty());
		return user;
	}

	static ChannelDto setupChannel(ChannelService channelService) {
		ChannelDto channel = channelService.createPublic(new PublicChannelCreateRequest("공지", "공지 채널입니다."));
		return channel;
	}

	static void messageCreateTest(MessageService messageService, ChannelDto channel, UserDto author) {
		MessageDto message = messageService.create(new MessageCreateRequest("안녕하세요.", channel.id(), author.id()), List.of());
		System.out.println("메시지 생성: " + message.id());
	}

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(DiscodeitApplication.class, args);

		UserService userService = context.getBean(UserService.class);
		ChannelService channelService = context.getBean(ChannelService.class);
		MessageService messageService = context.getBean(MessageService.class);

		UserDto user = setupUser(userService);
		ChannelDto channel = setupChannel(channelService);

		messageCreateTest(messageService, channel, user);
	}
}