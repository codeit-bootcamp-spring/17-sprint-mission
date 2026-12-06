package com.sprint.mission.discodeit;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.ChannelService;
import com.sprint.mission.discodeit.service.MessageService;
import com.sprint.mission.discodeit.service.UserService;
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;
import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;
import com.sprint.mission.discodeit.service.jcf.JCFMessageService;
import com.sprint.mission.discodeit.service.jcf.JCFUserService;
import com.sprint.mission.discodeit.entity.User;

import java.util.List;


public class JavaApplication {
    public static void main(String[] args) {
        UserService userService = new FileUserService();

        User woody = userService.create("woody", "woody@codeit.com", "woody1234");
        User buzz = userService.create("buzz", "buzz@codeit.com", "buzz1234");
        System.out.println("등록 :" + woody);
        System.out.println("등록 :" + buzz);

        User found =userService.find(woody.getId());
        System.out.println("단건 조회:" + found);

        List<User> users = userService.findAll();
        System.out.println("다건 조회: " + users.size() + "명");

        userService.update(woody.getId(), "woody2", "woody2@codeit.com", "woody5678");
        System.out.println("수정 후: " + userService.find(woody.getId()));

        userService.delete(buzz.getId());
        System.out.println("삭제 후: " + userService.findAll().size() + "명");
        try {
            userService.find(buzz.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("삭제 확인: " + e.getMessage());
        }


        // ===== Channel =====
        ChannelService channelService = new FileChannelService();

        // 1. 등록
        Channel notice = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널입니다.");
        Channel secret = channelService.create(ChannelType.PRIVATE, "운영진", "운영진만 보는 채널");
        System.out.println("채널 등록: " + notice.getName() + " (" + notice.getType() + ")");
        System.out.println("채널 등록: " + secret.getName() + " (" + secret.getType() + ")");

        // 2. 조회 (단건)
        Channel foundChannel = channelService.find(notice.getId());
        System.out.println("채널 단건 조회: " + foundChannel.getName() + " - " + foundChannel.getDescription());

        // 3. 조회 (다건)
        System.out.println("채널 다건 조회: " + channelService.findAll().size() + "개");

        // 4. 수정
        channelService.update(notice.getId(), "공지사항", "중요한 공지를 올리는 채널");

        // 5. 수정된 데이터 조회
        Channel updatedChannel = channelService.find(notice.getId());
        System.out.println("채널 수정 후: " + updatedChannel.getName() + " - " + updatedChannel.getDescription());

        // 6. 삭제
        channelService.delete(secret.getId());

        // 7. 삭제 확인
        System.out.println("채널 삭제 후: " + channelService.findAll().size() + "개");
        try {
            channelService.find(secret.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("채널 삭제 확인: " + e.getMessage());
        }

        // ===== Message =====
        MessageService messageService = new FileMessageService();

        // 1. 등록
        Message hello = messageService.create("안녕하세요.", notice.getId(), woody.getId());
        Message bye = messageService.create("다음에 봐요.", notice.getId(), woody.getId());
        System.out.println("메시지 등록: " + hello.getContent());
        System.out.println("메시지 등록: " + bye.getContent());

        // 2. 조회 (단건)
        Message foundMessage = messageService.find(hello.getId());
        System.out.println("메시지 단건 조회: " + foundMessage.getContent());

        // 3. 조회 (다건)
        System.out.println("메시지 다건 조회: " + messageService.findAll().size() + "개");

        // 4. 수정
        messageService.update(hello.getId(), "안녕하세요! 반갑습니다.");

        // 5. 수정된 데이터 조회
        System.out.println("메시지 수정 후: " + messageService.find(hello.getId()).getContent());

        // 6. 삭제
        messageService.delete(bye.getId());

        // 7. 삭제 확인
        System.out.println("메시지 삭제 후: " + messageService.findAll().size() + "개");
        try {
            messageService.find(bye.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("메시지 삭제 확인: " + e.getMessage());
        }
    }
}
