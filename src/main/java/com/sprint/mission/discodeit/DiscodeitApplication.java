package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class DiscodeitApplication {
//	 static User setupUser(UserService userService) {
//		User user = userService.create("woody", "woody@codeit.com", "woody1234");
//		return user;
//	}
//	static Channel setupChannel(ChannelService channelService) {
//		Channel channel = channelService.create(Channel.ChannelType.PUBLIC, "공지", "공지 채널입니다.");
//		return channel;
//	}
//	static void messageCreateTest(MessageService messageService, Channel channel, User author) {
//		Message message = messageService.create("hi", channel.getId(), author.getId());
//		System.out.println("메시지 생성: " + message.getId()); //이 아이디는 메세지의 고유 아이디이다
//	}

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(DiscodeitApplication.class, args);

		// 서비스 초기화 : new 대신 컨테이너에서  bean 꺼냄
		UserService userService = context.getBean(UserService.class);
		ChannelService channelService = context.getBean(ChannelService.class);
		MessageService messageService = context.getBean(MessageService.class);

		//셋업
		//User user = setupUser(userService);
		//Channel channel = setupChannel(channelService);
		// test
		//messageCreateTest(messageService, channel, user); //<-- author
		//jcf에 @Repository 를 붙이게 된다면 같은 타입의 Bean 이 두개가 되어서 실패하게 된다 1209수요일 실습의 연장선
	}
}
