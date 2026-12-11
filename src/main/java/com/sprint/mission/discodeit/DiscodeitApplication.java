package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.dto.UserCreateRequest;
import com.sprint.mission.discodeit.dto.UserDto;
import com.sprint.mission.discodeit.dto.UserUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

import java.util.List;
import java.util.UUID;

@Slf4j
@SpringBootApplication
public class DiscodeitApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext ctx = SpringApplication.run(DiscodeitApplication.class, args);
//		System.out.println("한글테스트");
//		log.info("한글테스트2");
//
//		//컨테이너가 알아서 넣어줘서 필요없음.
//		UserRepository userRepository = ctx.getBean(UserRepository.class);
//		ChannelRepository channelRepository = ctx.getBean(ChannelRepository.class);
//		MessageRepository messageRepository = ctx.getBean(MessageRepository.class);

		UserService userService = ctx.getBean(UserService.class);
		ChannelService channelService = ctx.getBean(ChannelService.class);
		MessageService messageService = ctx.getBean(MessageService.class);

		test(() -> userService.create(new UserCreateRequest("김코딩", "kimcoding@codeit.com", "kim1234"), null));
		test(() -> userService.create(new UserCreateRequest("이코딩", "leecoding@codeit.com", "lee1234"), null));
		test(() -> userService.create(new UserCreateRequest("최코딩", "choicoding@codeit.com", "choi1234"), null));

		UserDto user = userService.findByName("김코딩");

		Channel channel = channelService.create(ChannelType.PUBLIC, "채널1", "공개 채널입니다");

		channelService.create(ChannelType.PRIVATE, "채널2", "비공개 채널입니다");
		channelService.create(ChannelType.PUBLIC, "채널3", "채널3입니다");

		messageService.create(user.id(), channel.getId(),null, "메세지1");
		messageService.create(user.id(), channel.getId(),null, "메세지2");
		messageService.create(user.id(), channel.getId(),null, "메세지3");


		System.out.println("\n===== 조회(단건, 다건) =====");
		System.out.println("유저 조회:");
		userService.findAll().forEach(x -> System.out.println(String.format("%s(%s)", x.username(), x.id())));
		System.out.println("\n채널 조회:");
		channelService.readAll().forEach(x -> System.out.println(String.format("%s(%s)", x.getName(), x.getId())));
		System.out.println("\n메세지 조회:");
		messageService.readAll().forEach(x -> System.out.println(String.format("%s(%s)", x.getText(), x.getId())));


		System.out.println("\n1명 조회:");
		UserDto foundUser = userService.find(user.id());
		System.out.printf("%s(%s)%n", foundUser.username(), foundUser.id());


		System.out.println("\n===== 수정 =====");
		userService.update(new UserUpdateRequest(user.id(), "박수정","",""), null);

		System.out.println("\n===== 수정된 데이터 조회 =====");
		userService.findAll().forEach(x -> System.out.println(String.format("%s(%s)", x.username(), x.id())));


		System.out.println("\n===== 삭제 =====");
		userService.delete(user.id());


		System.out.println("\n===== 삭제 조회 =====");
		userService.findAll().forEach(x -> System.out.println(String.format("%s(%s)", x.username(), x.id())));


	}


	private static void test(Runnable body) {
		try {
			body.run();
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

}
