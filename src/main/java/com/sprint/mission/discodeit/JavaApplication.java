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
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;
import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;
import com.sprint.mission.discodeit.service.jcf.JCFMessageService;
import com.sprint.mission.discodeit.service.jcf.JCFUserService;

public class JavaApplication {
    public static void main(String[] args) {

        UserService userService = new JCFUserService();

        User woody = userService.create("woody", "woody@codeit.com", "woody1234");

        User foundUser = userService.find(woody.getId());

        System.out.println(foundUser.getId());
        System.out.println(foundUser.getUsername());
        System.out.println(foundUser.getEmail());
        System.out.println(woody.getId().equals(foundUser.getId()));

        User buzz = userService.create("buzz", "buzz@codeit.com", "buzz1234");

        System.out.println("전체 사용자 수: " + userService.findAll().size());

        userService.update(woody.getId(), "woody2", "woody@codeit.com", "newpass");

        System.out.println("수정 후 이름: " + userService.find(woody.getId()).getUsername());

        userService.delete(woody.getId());

        System.out.println("삭제 후 사용자 수: " + userService.findAll().size());

        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }

        ChannelService channelService = new JCFChannelService();

        Channel notice = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널입니다.");

        Channel memo = channelService.create(ChannelType.PRIVATE, "메모", "비공개 채널입니다.");

        Channel foundChannel = channelService.find(notice.getId());

        System.out.println(foundChannel.getId());
        System.out.println(foundChannel.getName());
        System.out.println(foundChannel.getDescription());

        channelService.create(ChannelType.PUBLIC, "자기소개", "자기소개 채널입니다.");

        System.out.println("전체 채널 수: " + channelService.findAll().size());

        channelService.update(notice.getId(), "장기자랑", "장기자랑 채널입니다.");

        System.out.println("수정 후 채널: " + channelService.find(notice.getId()).getName());

        channelService.delete(notice.getId());

        System.out.println("삭제 후 채널 수: " + channelService.findAll().size());

        try {
            channelService.find(notice.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }

        MessageService messageService = new JCFMessageService();

        Message hello = messageService.create("Rice 투 美츄.", memo.getId(), buzz.getId());

        Message foundMessage = messageService.find(hello.getId());

        System.out.println(foundMessage.getId());
        System.out.println(foundMessage.getContent());
        System.out.println(hello.getId().equals(foundMessage.getId()));
        System.out.println(memo.getId().equals(foundMessage.getChannelId()));
        System.out.println(buzz.getId().equals(foundMessage.getAuthorId()));

        messageService.create("Nice to meet you.", memo.getId(), buzz.getId());

        System.out.println("전체 메시지 수: " + messageService.findAll().size());

        messageService.update(hello.getId(), "반갑습니다.");

        System.out.println("수정 후 메시지: " + messageService.find(hello.getId()).getContent());

        messageService.delete(hello.getId());

        System.out.println("삭제 후 메시지 수: " + messageService.findAll().size());

        try {
            messageService.find(hello.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }

        fileUserServiceTest();
        fileChannelServiceTest();
        fileMessageServiceTest();

        System.out.printf("\n--- JCFRepository Test ---\n");

        repositoryTest(new JCFUserRepository(), new JCFChannelRepository(), new JCFMessageRepository());

        System.out.printf("\n--- FileRepository Test ---\n");

        repositoryTest(new FileUserRepository(), new FileChannelRepository(), new FileMessageRepository());
    }

    private static void fileUserServiceTest() {
        UserService userService = new FileUserService();

        System.out.printf("\n--- FileUserService Test ---\n");

        int beforeCount = userService.findAll().size();

        // 1. 등록
        User woody = userService.create("woody", "woody@codeit.com", "woody1234");

        System.out.println("생성된 사용자 ID: " + woody.getId());

        // 2. 단건 조회
        User foundUser = userService.find(woody.getId());

        System.out.println("조회된 사용자 이름: " + foundUser.getUsername());
        System.out.println("UUID 일치: " + woody.getId().equals(foundUser.getId()));

        // 3. 전체 조회
        System.out.println("등록 전 사용자 수: " + beforeCount);
        System.out.println("등록 후 사용자 수: " + userService.findAll().size());

        // 4. 수정
        userService.update(woody.getId(), "woody2", "woody@codeit.com", "newpass");

        // 5. 수정된 데이터 조회
        System.out.println("수정 후 이름: " + userService.find(woody.getId()).getUsername());

        // 6. 삭제
        userService.delete(woody.getId());

        System.out.println("삭제 후 사용자 수: " + userService.findAll().size());

        // 7. 삭제 여부 확인
        try {
            userService.find(woody.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }

    private static void fileChannelServiceTest() {
        ChannelService channelService = new FileChannelService();

        System.out.printf("\n--- FileChannelService Test ---\n");

        int beforeCount = channelService.findAll().size();

        // 생성
        Channel channel = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널입니다.");

        // 단건 조회
        Channel foundChannel = channelService.find(channel.getId());

        System.out.println("조회된 채널 이름: " + foundChannel.getName());
        System.out.println("채널 타입: " + foundChannel.getType());
        System.out.println("UUID 일치: " + channel.getId().equals(foundChannel.getId()));

        // 전체 조회
        System.out.println("등록 전 채널 수: " + beforeCount);
        System.out.println("등록 후 채널 수: " + channelService.findAll().size());

        // 수정
        channelService.update(channel.getId(), "장기자랑", "장기자랑 채널입니다.");

        System.out.println("수정 후 채널 이름: " + channelService.find(channel.getId()).getName());

        // 삭제
        channelService.delete(channel.getId());

        System.out.println("삭제 후 채널 수: " + channelService.findAll().size());

        try {
            channelService.find(channel.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }
    }

    private static void fileMessageServiceTest() {
        UserService userService = new FileUserService();
        ChannelService channelService = new FileChannelService();
        MessageService messageService = new FileMessageService();

        System.out.printf("\n--- FileMessageService Test ---\n");

        // 메시지 테스트에 필요한 사용자와 채널 생성
        User buzz = userService.create("buzz", "buzz@codeit.com", "buzz1234");

        Channel memo = channelService.create(ChannelType.PRIVATE, "메모", "비공개 채널입니다.");

        int beforeCount = messageService.findAll().size();

        // 생성
        Message message = messageService.create("Rice 투 美츄.", memo.getId(), buzz.getId());

        // 단건 조회
        Message foundMessage = messageService.find(message.getId());

        System.out.println("조회된 메시지: " + foundMessage.getContent());
        System.out.println("UUID 일치: " + message.getId().equals(foundMessage.getId()));
        System.out.println("채널 ID 일치: " + memo.getId().equals(foundMessage.getChannelId()));
        System.out.println("작성자 ID 일치: " + buzz.getId().equals(foundMessage.getAuthorId()));

        // 전체 조회
        System.out.println("등록 전 메시지 수: " + beforeCount);
        System.out.println("등록 후 메시지 수: " + messageService.findAll().size());

        // 수정
        messageService.update(message.getId(), "반갑습니다.");

        System.out.println("수정 후 메시지: " + messageService.find(message.getId()).getContent());

        // 삭제
        messageService.delete(message.getId());

        System.out.println("삭제 후 메시지 수: " + messageService.findAll().size());

        try {
            messageService.find(message.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }

        // 테스트용 채널 및 사용자 정리
        channelService.delete(memo.getId());
        userService.delete(buzz.getId());
    }

    private static void repositoryTest(UserRepository userRepository, ChannelRepository channelRepository, MessageRepository messageRepository) {
        // 저장
        User user = new User("test", "test@codeit.com", "test1234");
        Channel channel = new Channel(ChannelType.PUBLIC, "테스트", "테스트 채널");
        Message message = new Message("안녕하세요", channel.getId(), user.getId());

        userRepository.save(user);
        channelRepository.save(channel);
        messageRepository.save(message);

        // 단건 조회
        System.out.println("User 조회: " + userRepository.findById(user.getId()).isPresent());
        System.out.println("Channel 조회: " + channelRepository.findById(channel.getId()).isPresent());
        System.out.println("Message 조회: " + messageRepository.findById(message.getId()).isPresent());

        // 전체 조회
        System.out.println("전체 사용자 수: " + userRepository.findAll().size());
        System.out.println("전체 채널 수: " + channelRepository.findAll().size());
        System.out.println("전체 메시지 수: " + messageRepository.findAll().size());

        // 수정 후 저장
        user.update("test2", "test@codeit.com", "test1234");
        channel.update("수정 채널", "수정 설명");
        message.update("수정 메시지");

        userRepository.save(user);
        channelRepository.save(channel);
        messageRepository.save(message);

        System.out.println("수정된 사용자: " + userRepository.findById(user.getId()).orElseThrow().getUsername());
        System.out.println("수정된 채널: " + channelRepository.findById(channel.getId()).orElseThrow().getName());
        System.out.println("수정된 메시지: " + messageRepository.findById(message.getId()).orElseThrow().getContent());

        // 존재 여부 확인
        System.out.println("User 존재: " + userRepository.existsById(user.getId()));
        System.out.println("Channel 존재: " + channelRepository.existsById(channel.getId()));
        System.out.println("Message 존재: " + messageRepository.existsById(message.getId()));

        // 삭제
        messageRepository.deleteById(message.getId());
        channelRepository.deleteById(channel.getId());
        userRepository.deleteById(user.getId());

        // 삭제 확인
        System.out.println("User 삭제 확인: " + !userRepository.existsById(user.getId()));
        System.out.println("Channel 삭제 확인: " + !channelRepository.existsById(channel.getId()));
        System.out.println("Message 삭제 확인: " + !messageRepository.existsById(message.getId()));
    }
}
