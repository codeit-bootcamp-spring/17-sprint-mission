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
import com.sprint.mission.discodeit.service.file.FileChannelService;
import com.sprint.mission.discodeit.service.file.FileMessageService;
import com.sprint.mission.discodeit.service.file.FileUserService;
import com.sprint.mission.discodeit.service.jcf.JCFChannelService;
import com.sprint.mission.discodeit.service.jcf.JCFMessageService;
import com.sprint.mission.discodeit.service.jcf.JCFUserService;

import java.util.UUID;

public class JavaApplication {

//    static User setupUser(UserService userService) {
//        User user = userService.create("woody", "woody@codeit.com", "woody1234");
//        return user;
//    }
//
//    static Channel setupChannel(ChannelService channelService) {
//        Channel channel = channelService.create(ChannelType.PUBLIC, "공지", "공지 채널입니다.");
//        return channel;
//    }
//
//    static void messageCreateTest(MessageService messageService, Channel channel, User author) {
//        Message message = messageService.create("안녕하세요.", channel.getId(), author.getId());
//        System.out.println("메시지 생성: " + message.getId());
//    }

    public static void main(String[] args){
//        // Repository 초기화
//        UserRepository userRepository = new JCFUserRepository();
//        ChannelRepository channelRepository = new JCFChannelRepository();
//        MessageRepository messageRepository = new JCFMessageRepository();
//
//// 서비스 초기화
//        UserService userService = new BasicUserService(userRepository);
//        ChannelService channelService = new BasicChannelService(channelRepository);
//        MessageService messageService = new BasicMessageService(messageRepository, channelRepository, userRepository);
//
//        // 셋업
//        User user = setupUser(userService);
//        Channel channel = setupChannel(channelService);
//        // 테스트
//        messageCreateTest(messageService, channel, user);

        JCFUserService userService = new JCFUserService(new JCFUserRepository());
        JCFChannelService channelService = new JCFChannelService(new JCFChannelRepository());
        JCFMessageService messageService = new JCFMessageService(userService, channelService, new JCFMessageRepository());

        FileUserService fileUserService = new FileUserService();
        FileChannelService fileChannelService = new FileChannelService();
        FileMessageService fileMessageService = new FileMessageService(fileUserService, fileChannelService);

        UserRepository jcfUserRepository = new JCFUserRepository();
        UserRepository fileUserRepository = new FileUserRepository();
        BasicUserService basicJCFUserService = new BasicUserService(jcfUserRepository);
        BasicUserService basicFileUserService = new BasicUserService(fileUserRepository);

        ChannelRepository jcfChannelRepository = new JCFChannelRepository();
        ChannelRepository fileChannelRepository = new FileChannelRepository();
        BasicChannelService basicJCFChannelService = new BasicChannelService(jcfChannelRepository);
        BasicChannelService basicFileChannelService = new BasicChannelService(fileChannelRepository);

        MessageRepository jcfMessageRepository = new JCFMessageRepository();
        MessageRepository fileMessageRepository = new FileMessageRepository();
        BasicMessageService basicJCFMessageService = new BasicMessageService(jcfMessageRepository,
                jcfChannelRepository, jcfUserRepository);
        BasicMessageService basicFileMessageService = new BasicMessageService(fileMessageRepository,
                fileChannelRepository, fileUserRepository);


        //JCF Service
        // User 1. 등록
        User user = userService.create("JCF 유저1", "code12@sss.com", "aaaaa");
        User userTest = userService.create("JCF 테스트 유저", "fdfs34@sss.com", "bbbbb");
        userService.create("JCF 유저2", "hhhfgb@xcs.net", "ccccc");

        // User 2. 조회
        System.out.println("===  JCF User 조회 테스트 ===");
        System.out.println("단건 조회:  " + userService.find(user.getId()));
        System.out.println("다건 조회: " + userService.findAll());
        System.out.println();

        // User 3. 수정
        System.out.println("===  JCF User 수정 테스트 ===");
        System.out.println("수정 전: " + userService.find(userTest.getId()));
        userService.update(userTest.getId(), "JCF 테스트 유저 수정", "qwer12@dd.net", "11111");
        System.out.println("수정 후: " + userService.find(userTest.getId()));
        System.out.println();

         // User 4. 삭제
        System.out.println("===  JCF User 삭제 테스트 ===");
        System.out.println("삭제 전 : " + userService.findAll().size() + "명");
        userService.delete(userTest.getId());
        System.out.println("삭제 후 : " + userService.findAll().size() + "명");
        userService.find(userTest.getId());
        System.out.println();

        // Channel 1. 등록
        Channel channel = channelService.create(ChannelType.PRIVATE, "JCF 비공개 채널1", "비공개 채널 예시1");
        Channel channelTest = channelService.create(ChannelType.PRIVATE, "JCF 테스트 채널", "비공개 채널 예시2");
        channelService.create(ChannelType.PUBLIC, "JCF 공개 채널1", "공개 채널 예시1");


        // Channel 2. 조회
        System.out.println("===  JCF Channel 조회 테스트 ===");

        System.out.println("단건 조회: " + channelService.find(channel.getId()));
        System.out.println("다건 조회: " + channelService.findAll());
        System.out.println();

        // Channel 3. 수정
        System.out.println("===  JCF Channel 수정 테스트 ===");

        System.out.println("수정 전: " + channelService.find(channelTest.getId()));
        channelService.update(channelTest.getId(), ChannelType.PUBLIC, "JCF 테스트 공개 채널", "비공개에서 공개 채널로 수정");
        System.out.println("수정 후: " + channelService.find(channelTest.getId()));
        System.out.println();

        // Channel 4. 삭제
        System.out.println("===  JCF Channel 삭제 테스트 ===");
        System.out.println("삭제 전: " + channelService.findAll().size() + "개");
        channelService.delete(channelTest.getId());
        System.out.println("삭제 후: " + channelService.findAll().size() + "개");
        System.out.println();

        // Message 1. 생성
        System.out.println("===  JCF Message 생성 테스트 ===");
        Message message = messageService.create("JCF 메시지1", channel.getId(), user.getId());
        Message messageTest = messageService.create("JCF 테스트 메시지", channel.getId(), user.getId());
        messageService.create("JCF 메시지2", channel.getId(), user.getId());
        System.out.println();

        // Message 2. 조회
        System.out.println("===  JCF Message 조회 테스트 ===");
        System.out.println("단건 조회: " + messageService.find(message.getId()));
        System.out.println("다건 조회: " + messageService.findAll());
        System.out.println();

        // Message 3. 수정
        System.out.println("===  JCF Message 수정 테스트 ===");
        System.out.println("수정 전: " + messageService.find(messageTest.getId()));
        messageService.update(messageTest.getId(), "JCF 테스트 메시지 수정", channel.getId());
        System.out.println("수정 후: " + messageService.find(messageTest.getId()));
        System.out.println();

        // Message 4. 삭제
        System.out.println("===  JCF Message 수정 테스트 ===");
        System.out.println("삭제 전: " + messageService.findAll().size() + "개");
        messageService.delete(messageTest.getId());
        System.out.println("삭제 후: " + messageService.findAll().size() + "개");
        messageService.find(messageTest.getId());
        System.out.println();

        // Message 검증 테스트
        System.out.println("=== JCF Message 검증 테스트 ===");
        messageService.create("등록되지 않은 사용자: ", channel.getId(), UUID.randomUUID());
        messageService.create("등록되지 않은 채널: ", UUID.randomUUID(), user.getId());
        messageService.create("JCF 검증용 메시지", channel.getId(), user.getId());
        System.out.println("검증 조회: " + messageService.findAll().size() + "개");
        System.out.println();

         // File IO

        // File User 1. 생성
        User fileUser = fileUserService.create("File 유저1", "erer23@dede.com", "1234");
        User fileUserTest = fileUserService.create("File 테스트 유저", "csf6f@dede.com", "0000");
        fileUserService.create("File 유저2", "qqqq1111@dede.com", "1234");

        // File User 2. 조회
        System.out.println("=== FileIO User 조회 테스트 ===");
        System.out.println("단건 조회: " + fileUserService.find(fileUser.getId()));
        System.out.println("다건 조회: " + fileUserService.findAll());
        System.out.println();

        // File User 3. 삭제
        System.out.println("=== FileIO User 삭제 테스트 ===");
        System.out.println("삭제 전: " + fileUserService.findAll().size() + "명");
        fileUserService.delete(fileUserTest.getId());
        System.out.println("삭제한 사용자: " + fileUserService.find(fileUserTest.getId()));
        System.out.println("삭제 후: " + fileUserService.findAll().size() + "명");
        System.out.println();

        // File User 4. 수정
        System.out.println("=== FileIO User 수정 테스트 ===");
        System.out.println("수정 전: " + fileUserService.find(fileUser.getId()));
        fileUserService.update(fileUser.getId(), "File 테스트 유저 수정", "modify12@ss.com", "mmmmmmm");
        System.out.println("수정 후: " + fileUserService.find(fileUser.getId()));
        System.out.println();


        // File Channel 1. 생성
        Channel fileChannel = fileChannelService.create(ChannelType.PRIVATE, "File 비공개 채널1", "비공개 1채널입니다.");
        Channel fileChannel2 = fileChannelService.create(ChannelType.PRIVATE, "File 비공개 채널2", "비공개 2채널입니다.");
        Channel fileChannelTest = fileChannelService.create(ChannelType.PUBLIC, "File 테스트 채널", "테스트 채널입니다.");


        // File Channel 2. 조회
        System.out.println("=== FileIO Channel 조회 테스트 ===");
        System.out.println("단건 조회: " + fileChannelService.find(fileChannel.getId()));
        System.out.println("다건 조회: " + fileChannelService.findAll());
        System.out.println();

        // File Channel 3. 수정
        System.out.println("=== FileIO Channel 수정 테스트 ===");
        System.out.println("수정 전: " + fileChannelService.find(fileChannelTest.getId()));
        fileChannelService.update(fileChannelTest.getId(), ChannelType.PRIVATE, "File 테스트 채널 수정", "공개에서 비공개 채널로 수정");
        System.out.println("수정 후: " + fileChannelService.find(fileChannelTest.getId()));
        System.out.println();

        // File Channel 4. 삭제
        System.out.println("=== FileIO Channel 삭제 테스트 ===");
        System.out.println("삭제 전: " + fileChannelService.findAll().size()+"개");
        fileChannelService.delete(fileChannelTest.getId());
        System.out.println("삭제한 채널: " + fileChannelService.find(fileChannelTest.getId()));
        System.out.println("삭제 후: " + fileChannelService.findAll().size()+"개");
        System.out.println();

        // File Message 1. 생성
        System.out.println("=== FileIO Message 생성 검증 테스트 ===");
        Message fileMessage = fileMessageService.create("File 메시지1", fileChannel.getId(), fileUser.getId());
        fileMessageService.create("File 메시지2", fileChannel2.getId(), fileUser.getId());
        Message fileMessageTest = fileMessageService.create("File 테스트 메시지", fileChannel2.getId(), fileUser.getId());
        System.out.println();

        // File Message 2. 조회
        System.out.println("=== FileIO Message 조회 테스트 ===");
        System.out.println("단건 조회: " + fileMessageService.find(fileMessage.getId()));
        System.out.println("다건 조회: " + fileMessageService.findAll());
        System.out.println();

        // File Message 3. 수정
        System.out.println("=== FileIO Message 수정 테스트 ===");
        System.out.println("수정 전: " + fileMessageService.find(fileMessageTest.getId()));
        fileMessageService.update(fileMessageTest.getId(), "File 테스트 메시지 수정", fileChannel.getId());
        System.out.println("수정 후: " + fileMessageService.find(fileMessageTest.getId()));
        System.out.println();

        // File Message 4. 삭제
        System.out.println("=== FileIO Message 삭제 테스트 ===");
        System.out.println("삭제 전: " + fileMessageService.findAll().size()+"개");
        fileMessageService.delete(fileMessageTest.getId());
        System.out.println("삭제한 메시지: " + fileMessageService.find(fileMessageTest.getId()));
        System.out.println("삭제 후: " + fileMessageService.findAll().size()+"개");
        System.out.println();

        // 레포지토리 저장 로직 구현

        // Repository User 1. 생성
        User userRep = userService.create("JCF 저장소 유저1", "code12@sss.com", "aaaaa");
        User userRep2 = userService.create("JCF 저장소 유저2", "code34@sss.com", "bbbbb");
        User userRepTest = userService.create("JCF 저장소 테스트 유저", "test@sss.com", "ccccc");

        // Repository User 2. 조회
        System.out.println("===  JCF User Repository 조회 테스트 ===");
        System.out.println("단건 조회: " + userService.find(userRep.getId()));
        System.out.println("다건 조회: " + userService.findAll());
        System.out.println();

        // Repository User 3. 수정
        System.out.println("===  JCF User Repository 수정 테스트 ===");
        System.out.println("수정 전: " + userService.find(userRepTest.getId()));
        userService.update(userRepTest.getId(), "JCF 저장소 테스트 유저 수정", "modTest@com", "modify");
        System.out.println("수정 후: " + userService.find(userRepTest.getId()));
        System.out.println();

        // Repository User 4. 삭제
        System.out.println("===  JCF User Repository 수정 테스트 ===");
        System.out.println("삭제 전: " + userService.findAll().size() + "개");
        userService.delete(userRepTest.getId());
        System.out.println("삭제한 유저: " + userService.find(userRepTest.getId()));
        System.out.println("삭제 후: " + userService.findAll().size() + "개");
        System.out.println();

        // Repository Channel 1. 생성
        Channel channelRep = channelService.create(ChannelType.PRIVATE, "JCF 저장소 비공개 채널1", "비공개 1채널입니다.");
        Channel channelRep2 = channelService.create(ChannelType.PUBLIC, "JCF 저장소 공개 채널1", "공개 1채널입니다.");
        Channel channelRepTest = channelService.create(ChannelType.PUBLIC, "JCF 저장소 테스트 공개 채널", "공개 테스트 채널입니다.");
        System.out.println();

        // Repository Channel 2. 조회
        System.out.println("===  JCF Channel Repository 조회 테스트 ===");
        System.out.println("단건 조회: " + channelService.find(channelRep.getId()));
        System.out.println("다건 조회: " + channelService.findAll());
        System.out.println();

        // Repository Channel 3. 수정
        System.out.println("===  JCF Channel Repository 수정 테스트 ===");
        System.out.println("수정 전: " + channelService.find(channelRepTest.getId()));
        channelService.update(channelRepTest.getId(), ChannelType.PRIVATE, "JCF 저장소 테스트 채널 수정", "공개 테스트 채널에서 비공개로 수정");
        System.out.println("수정 후: " + channelService.find(channelRepTest.getId()));
        System.out.println();

        // Repository Channel 4. 삭제
        System.out.println("===  JCF Channel Repository 삭제 테스트 ===");
        System.out.println("삭제 전: " + channelService.findAll().size() + "개");
        channelService.delete(channelRepTest.getId());
        System.out.println("삭제한 채널: " + channelService.find(channelRepTest.getId()));
        System.out.println("삭제 후: " + channelService.findAll().size() + "개");
        System.out.println();

        // Repository Message 1. 생성
        Message messageRep = messageService.create("JCF 저장소 메시지1", channelRep.getId(), userRep.getId());
        Message messageRep2 = messageService.create("JCF 저장소 메시지2", channelRep.getId(), userRep.getId());
        Message messageRepTest = messageService.create("JCF 저장소 테스트 메시지", channelRep.getId(), userRep.getId());
        System.out.println();

        // Repository Message 2. 조회
        System.out.println("===  JCF Message Repository 조회 테스트 ===");
        System.out.println("단건 조회: " + messageService.find(messageRep.getId()));
        System.out.println("다건 조회: " + messageService.findAll());
        System.out.println();

        // Repository Message 3. 수정
        System.out.println("===  JCF Message Repository 수정 테스트 ===");
        System.out.println("수정 전: " + messageService.find(messageRepTest.getId()));
        messageService.update(messageRepTest.getId(), "JCF 저장소 테스트 메시지 수정", channelRep2.getId());
        System.out.println("수정 후: " + messageService.find(messageRepTest.getId()));
        System.out.println();

        // Repository Message 4. 삭제
        System.out.println("===  JCF Message Repository 삭제 테스트 ===");
        System.out.println("삭제 전: " + messageService.findAll().size() + "개");
        messageService.delete(messageRepTest.getId());
        System.out.println("삭제한 채널: " + messageService.find(messageRepTest.getId()));
        System.out.println("삭제 후: " + messageService.findAll().size() + "개");
        System.out.println();

        User fileUserRep = fileUserService.create("File 저장소 유저1", "qwe@sfs.com", "1111");
        fileUserService.create("File 저장소 유저2", "dfsf@bbfdv.com", "2222");
        User fileUserRepTest = fileUserService.create("File 저장소 테스트 유저", "test@bbfdv.com", "ttttt");

        System.out.println("===  File User Repository 조회 테스트 ===");
        System.out.println("단건 조회: " + fileUserService.find(fileUserRep.getId()));
        System.out.println("다건 조회: " + fileUserService.findAll());
        System.out.println();

        System.out.println("===  File User Repository 수정 테스트 ===");
        System.out.println("수정 전: " + fileUserService.find(fileUserRepTest.getId()));
        fileUserService.update(fileUserRepTest.getId(), "File 저장소 테스트 유저 수정", "testFinish@bbfdv.com", "test");
        System.out.println("수정 후: " + fileUserService.find(fileUserRepTest.getId()));
        System.out.println();

        System.out.println("===  File User Repository 삭제 테스트 ===");
        System.out.println("삭제 전: " + fileUserService.findAll().size() + "개");
        fileUserService.delete(fileUserRepTest.getId());
        System.out.println("삭제한 채널: " + fileUserService.find(fileUserRepTest.getId()));
        System.out.println("삭제 후: " + fileUserService.findAll().size() + "개");
        System.out.println();

        Channel fileChannelRep = fileChannelService.create(ChannelType.PRIVATE, "File 저장소 비공개 채널1", "비공개 채널1입니다.");
        Channel fileChannelRep2 = fileChannelService.create(ChannelType.PUBLIC, "File 저장소 공개 채널1", "공개 채널1입니다.");
        Channel fileChannelRepTest = fileChannelService.create(ChannelType.PRIVATE, "File 저장소 테스트 비공개 채널", "테스트 비공개 채널입니다.");

        System.out.println("===  File Channel Repository 조회 테스트 ===");
        System.out.println("단건 조회: " + fileChannelService.find(fileChannelRep.getId()));
        System.out.println("다건 조회: " + fileChannelService.findAll());
        System.out.println();

        System.out.println("===  File Channel Repository 수정 테스트 ===");
        System.out.println("수정 전: " + fileChannelService.find(fileChannelRepTest.getId()));
        fileChannelService.update(fileChannelRepTest.getId(), ChannelType.PUBLIC, "File 저장소 테스트 공개 채널로 수정", "테스트 공개 채널입니다.");
        System.out.println("수정 후: " + fileChannelService.find(fileChannelRepTest.getId()));
        System.out.println();

        System.out.println("===  File Channel Repository 삭제 테스트 ===");
        System.out.println("삭제 전: " + fileChannelService.findAll().size() + "개");
        fileChannelService.delete(fileChannelRepTest.getId());
        System.out.println("삭제한 채널: " + fileChannelService.find(fileChannelRepTest.getId()));
        System.out.println("삭제 후: " + fileChannelService.findAll().size() + "개");
        System.out.println();

        Message fileMessageRep = fileMessageService.create("File 저장소 메시지1", fileChannelRep.getId(), fileUserRep.getId());
        Message fileMessageRep2 = fileMessageService.create("File 저장소 메시지2", fileChannelRep.getId(), fileUserRep.getId());
        Message fileMessageRepTest = fileMessageService.create("File 저장소 테스트 메시지", fileChannelRep.getId(), fileUserRep.getId());

        System.out.println("===  File Message Repository 조회 테스트 ===");
        System.out.println("단건 조회: " + fileMessageService.find(fileMessageRep.getId()));
        System.out.println("다건 조회: " + fileMessageService.findAll());
        System.out.println();

        System.out.println("===  File Message Repository 수정 테스트 ===");
        System.out.println("수정 전: " + fileMessageService.find(fileMessageRepTest.getId()));
        fileMessageService.update(fileMessageRepTest.getId(), "File 저장소 테스트 메시지 수정", fileChannelRep2.getId());
        System.out.println("수정 후: " + fileMessageService.find(fileMessageRepTest.getId()));
        System.out.println();

        System.out.println("===  File Message Repository 삭제 테스트 ===");
        System.out.println("삭제 전: " + fileMessageService.findAll().size() + "개");
        fileMessageService.delete(fileMessageRepTest.getId());
        System.out.println("삭제 후: " + fileMessageService.findAll().size() + "개");
        System.out.println();

        // BasicUserService
        System.out.println("=== Basic User ===");
        User userJCF = basicJCFUserService.create("basicJFCUserService", "email", "password");
        User userFile = basicFileUserService.create("basicFileUserService", "email", "password");

        System.out.println("JCF 유저 조회: "+basicJCFUserService.find(userJCF.getId()));
        System.out.println("File 유저 조회: "+basicFileUserService.find(userFile.getId()));
        System.out.println();

        basicJCFUserService.update(userJCF.getId(), "JCF 유저 수정", "JCF 유저 수정", "JCF 유저 수정");
        System.out.println("userJCF"+basicJCFUserService.find(userJCF.getId()));
        basicFileUserService.update(userFile.getId(), "File 유저 수정", "File 유저 수정", "File 유저 수정");
        System.out.println("userFile"+basicFileUserService.find(userFile.getId()));
        System.out.println();

//        basicJCFUserService.delete(userJCF.getId());
//        System.out.println("JCF 삭제 후: "+basicJCFUserService.findAll());
//        basicFileUserService.delete(userFile.getId());
//        System.out.println("File 삭제 후: "+basicFileUserService.findAll());
//        System.out.println();

        // BasicChannelService
        System.out.println("=== Basic Channel ===");
        Channel channelJCF = basicJCFChannelService.create(ChannelType.PUBLIC, "JFCChannelName", "JFCChannelDesc");
        Channel channelFile = basicFileChannelService.create(ChannelType.PUBLIC, "FileChannelName", "FileChannelDesc");

        System.out.println("JCF 채널 조회: "+basicJCFChannelService.find(channelJCF.getId()));
        System.out.println("File 채널 조회: "+basicFileChannelService.find(channelFile.getId()));
        System.out.println();

        basicJCFChannelService.update(channelJCF.getId(), ChannelType.PRIVATE, "JCF 채널 수정", "JCF 채널 수정");
        System.out.println("channelJCF"+basicJCFChannelService.find(channelJCF.getId()));
        basicFileChannelService.update(channelFile.getId(), ChannelType.PRIVATE, "File 채널 수정", "File 채널 수정");
        System.out.println("channelFile"+basicFileChannelService.find(channelFile.getId()));
        System.out.println();

//        basicJCFChannelService.delete(channelJCF.getId());
//        System.out.println("JCF 삭제 후: "+basicJCFChannelService.findAll());
//        basicFileChannelService.delete(channelFile.getId());
//        System.out.println("File 삭제 후: "+basicFileChannelService.findAll());

        // BasicMessageService
        System.out.println("=== Basic Message ===");
        Message messageJCF = basicJCFMessageService.create("basicJFCMessageService", channelJCF.getId(), userJCF.getId());
        Message messageFile = basicFileMessageService.create("basicFileMessageService", channelFile.getId(), userFile.getId());

        System.out.println("JCF 메시지 조회: "+basicJCFMessageService.find(messageJCF.getId()));
        System.out.println("File 메시지 조회: "+basicFileMessageService.find(messageFile.getId()));
        System.out.println();

        basicJCFMessageService.update(messageJCF.getId(), "JCF 수정", channelJCF.getId());
        System.out.println("messageJCF"+basicJCFMessageService.find(messageJCF.getId()));
        basicFileMessageService.update(messageFile.getId(), "File 수정", channelFile.getId());
        System.out.println("messageFile"+basicFileMessageService.find(messageFile.getId()));
        System.out.println();

        basicJCFMessageService.delete(messageJCF.getId());
        System.out.println("JCF 삭제 후: "+basicJCFMessageService.findAll());
        basicFileMessageService.delete(messageFile.getId());
        System.out.println("File 삭제 후: "+basicFileMessageService.findAll());
    }

}
