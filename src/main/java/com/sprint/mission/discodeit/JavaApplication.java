package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.User;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.UserRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFChannelRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFMessageRepository;
import com.sprint.mission.discodeit.repository.jcf.JCFUserRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.basic.BasicChannelService;
import com.sprint.mission.discodeit.service.basic.BasicMessageService;
import com.sprint.mission.discodeit.service.basic.BasicUserService;

import static com.sprint.mission.discodeit.entity.ChannelType.PUBLIC;

public class JavaApplication {
    public static void main(String[] args) {

        // 1. Repository & Service 초기화 (File 테스트 시 JCF를 File로만 변경)
        UserRepository userRepository = new JCFUserRepository();
        ChannelRepository channelRepository = new JCFChannelRepository();
        MessageRepository messageRepository = new JCFMessageRepository();

        UserService userService = new BasicUserService(userRepository);
        ChannelService channelService = new BasicChannelService(channelRepository);
        MessageService messageService = new BasicMessageService(messageRepository, userRepository, channelRepository);

        // 2. User 테스트
        User woody = userService.create("woody", "woody@codeit.com", "woody1234");
        userService.create("buzz", "buzz@codeit.com", "buzz1234");

        System.out.println("단건 조회: " + userService.find(woody.getId()));
        System.out.println("다건 조회: " + userService.findAll().size() + "명");

        userService.update(woody.getId(), "woody2", "woody@codeit.com", "newpass");
        System.out.println("수정 후: " + userService.find(woody.getId()));

        // 3. Channel 테스트
        Channel notice = channelService.create(PUBLIC, "공지", "공지 채널입니다.");
        channelService.create(ChannelType.PRIVATE, "관리", "관리 채널입니다.");

        System.out.println("채널 단건 조회: " + channelService.find(notice.getId()));
        System.out.println("채널 다건 조회: " + channelService.findAll().size() + "개");

        channelService.update(notice.getId(), PUBLIC, "공지", "수정된 공지 채널입니다.");
        System.out.println("채널 수정 후: " + channelService.find(notice.getId()));

        // 4. Message 테스트 (User와 Channel이 삭제되기 전에 먼저 생성해야 함!)
        Message hello = messageService.create(notice.getId(), woody.getId(), "안녕하세요.");
        messageService.create(notice.getId(), woody.getId(), "두 번째 메시지입니다.");

        System.out.println("메시지 단건 조회: " + messageService.find(hello.getId()));
        System.out.println("메시지 다건 조회: " + messageService.findAll().size() + "개");

        messageService.update(hello.getId(), "수정된 메시지 내용");
        System.out.println("메시지 수정 후: " + messageService.find(hello.getId()));

        // 5. 삭제 테스트 (Message -> Channel -> User 순서로 삭제)
        messageService.delete(hello.getId());
        System.out.println("메시지 삭제 후: " + messageService.findAll().size() + "개");
        try {
            messageService.find(hello.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("메시지 삭제 확인: " + e.getMessage());
        }

        channelService.delete(notice.getId());
        System.out.println("채널 삭제 후: " + channelService.findAll().size() + "개");
        try {
            channelService.find(notice.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("채널 삭제 확인: " + e.getMessage());
        }

        userService.delete(woody.getId());
        System.out.println("삭제 후: " + userService.findAll().size() + "명");
        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }
}