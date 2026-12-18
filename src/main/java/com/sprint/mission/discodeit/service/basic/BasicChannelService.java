package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;

import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;

import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;

import com.sprint.mission.discodeit.service.ChannelService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BasicChannelService implements ChannelService {
    private final ChannelRepository channelRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MessageRepository messageRepository;
    private final BinaryContentRepository binaryContentRepository;
    //생성
    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest request) {
        Channel channel = channelRepository.save(new Channel(ChannelType.PUBLIC, request.name(), request.description()));
        return toDto(channel);
    }

    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest request) {
        //1. 참여자 목록 검증
        if(request == null || request.participantIds() == null) {
            throw new IllegalArgumentException("참여자 목록은 필수입니다.");
        }
        if(request.participantIds().contains(null)) {
            throw new IllegalArgumentException("참여자 목록에 Null을 포함할 수 없습니다.");
        }
        //2. 비공개 채널 생성
        Channel channel = channelRepository.save(new Channel(ChannelType.PRIVATE, null, null));
        //3. 참여자별 읽음 상태 생성
        for (UUID userId : request.participantIds()) {
            readStatusRepository.save(new ReadStatus(userId, channel.getId(), channel.getCreatedAt()));
        }
        return toDto(channel);
    }

    @Override
    public ChannelDto find(UUID channelId) {
        return toDto(findChannel(channelId));
    }
    @Override
    public List<ChannelDto> findAllByUserId(UUID userId) {
    // 1. 사용자가 참여한 채널 ID 목록 조회
    List<UUID> joinedChannelIds = readStatusRepository.findAllByUserId(userId)
            .stream()
            .map(ReadStatus::getChannelId)
            .toList();

    // 2. PUBLIC 채널 또는 사용자가 참여한 PRIVATE 채널만 조회
        return channelRepository.findAll().stream()
                .filter(channel ->
                        channel.getType() == ChannelType.PUBLIC
                || joinedChannelIds.contains(channel.getId()))
                .map(this::toDto)
                .toList();
    }

    @Override
    public ChannelDto update(UUID channelId, PublicChannelUpdateRequest request) {
        //1.채널 조회
        Channel channel = findChannel(channelId);

        //2.PRIVATE 채널이면 예외 발생
        if (channel.getType() == ChannelType.PRIVATE) {
            throw new IllegalArgumentException("PRIVATE 채널은 수정할 수 없습니다.");
        }
        //3.채널 이름과 설명 수정
        channel.update(request.name(), request.description());
        //4. 변경된 채널 다시 저장
        channelRepository.save(channel);

        return toDto(channel);
    }

    @Override
    public void delete(UUID channelId) {
        //1.채널 조회
        Channel channel = findChannel(channelId);
        //2.해당 채널의 메시지에 연결된 첨부파일 삭제
        for (Message message : messageRepository.findAllByChannelId(channel.getId())) {
            for (UUID attachmentId : message.getAttachmentIds()) {
                binaryContentRepository.deleteById(attachmentId);
            }
        }
        //3.해당 채널의 메세지 전체 삭제
        messageRepository.deleteAllByChannelId(channel.getId());
        //4. 해당 채널의 ReadStatus 전체 삭제
        readStatusRepository.deleteAllByChannelId(channel.getId());
        //5. 채널 삭제
        channelRepository.deleteById(channel.getId());
    }

    private Channel findChannel(UUID channelId) {
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다. id=" + channelId));
    }

    //Channel을 응답 DTO로 바꿉니다. find와 findAllByUserId가 함께 사용
    private ChannelDto toDto(Channel channel) {
        //이 채널 메세지 중 생성 시각이 늦은 것의 시각, 메시지가 없으면 null
        Instant lastMessageAt = messageRepository.findAllByChannelId(channel.getId()).stream()
                .map(Message::getCreatedAt)
                .max(Comparator.naturalOrder())
                .orElse(null);
        // PRIVATE이면 이 채널의 ReadStatus를 가진 사용자가 곧 참여자
        List<UUID> participantIds = channel.getType() == ChannelType.PRIVATE
                ? readStatusRepository.findAllByChannelId(channel.getId()).stream().map(ReadStatus::getUserId).toList()
                : List.of();
        return new ChannelDto(channel.getId(), channel.getType(), channel.getName(), channel.getDescription(),
                participantIds, lastMessageAt);
    }
}
