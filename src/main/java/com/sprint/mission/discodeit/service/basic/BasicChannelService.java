package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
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
    private final ReadStatusRepository readStatusRepository; //아직 구현체가 없음 그래서 bean 에러
    private final MessageRepository messageRepository;


    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest request) {
        Channel channel = channelRepository.save(new Channel(Channel.ChannelType.PUBLIC, // 전 미션에서 enum으로 만듬
                request.name(), request.description()));
        return toDto(channel);
    }
    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest request) {
        Channel channel = channelRepository.save(new Channel(Channel.ChannelType.PRIVATE, null, null));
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
    public List<ChannelDto> findAllByUserId(UUID userId){
        List<UUID> joinedChannelIds = //사용자가 참여한 채널 id 모으기
        readStatusRepository.findAllByUserId(userId).stream()
                .map(ReadStatus::getChannelId)
                .toList();
        return channelRepository.findAll().stream()
                .filter(c -> c.getType() == Channel.ChannelType.PUBLIC
                || joinedChannelIds.contains(c.getId()))
                .map(this::toDto)// 채널 여러개를 돌려주어야 함.
                .toList();
    }
    @Override
    public ChannelDto update(UUID channelId, PublicChannelUpdateRequest request) {
        Channel channel = findChannel(channelId);
        if (channel.getType() == Channel.ChannelType.PRIVATE) {
            throw new IllegalArgumentException("비공개 채널은 수정할 수 없습니다. id= " + channelId);
        }
        channel.update(request.newName(), request.newDescription());
        // 여기서 도메인(entity) Channel.java update 파라미터를 바꾸면 나중에 채널타입을 수정못하는거 아닌가요??
        // 일단 바꾸고 넘어갈게요!
        return toDto(channelRepository.save(channel));
    }
    @Override
    public void delete(UUID channelId) {
        findChannel(channelId);
        //없으면 여기서 예외
        messageRepository.deleteAllByChannelId(channelId);
        readStatusRepository.deleteAllByChannelId(channelId);
        channelRepository.deleteById(channelId);

    }

    private Channel findChannel(UUID channelId) {
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다. id= " + channelId));
    }

    private ChannelDto toDto(Channel channel){
        Instant lastMessageAt = messageRepository.findAllByChannelId(channel.getId()).stream()
                .map(Message::getCreatedAt)
                .max(Comparator.naturalOrder())
                .orElse(null);
        // PRIVATE 라면 이 채널의 ReadStatus를 가진 사용자가 곧 참여자.
        List<UUID> participantIds = channel.getType() == Channel.ChannelType.PRIVATE
                ? readStatusRepository.findAllByChannelId(channel.getId()).stream()
                .map(ReadStatus::getUserId)
                .toList() : List.of();
        return new ChannelDto(channel.getId(), channel.getType(), channel.getName(),
                channel.getDescription(), participantIds, lastMessageAt);
    }
}








