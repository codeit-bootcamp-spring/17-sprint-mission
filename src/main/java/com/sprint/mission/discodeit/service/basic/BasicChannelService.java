package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.*;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.ChannelRepository;
import com.sprint.mission.discodeit.repository.MessageRepository;
import com.sprint.mission.discodeit.repository.ReadStatusRepository;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

@Service
@RequiredArgsConstructor
public class BasicChannelService implements ChannelService {

  private final ChannelRepository channelRepository;
  private final ReadStatusRepository readStatusRepository;
  private final MessageRepository messageRepository;

  @Override
  public ChannelDto create(PublicChannelCreateRequest publicChannelCreateRequest) {

    Channel channel =
        channelRepository.save(
            new Channel(
                ChannelType.PUBLIC,
                publicChannelCreateRequest.name(),
                publicChannelCreateRequest.description()));
    return toDto(channel);
  }

  @Override
  public ChannelDto create(PrivateChannelCreateRequest privateChannelCreateRequest) {

    if (privateChannelCreateRequest.participantIds() == null
        || privateChannelCreateRequest.participantIds().isEmpty()) {
      throw new IllegalArgumentException("participantIds는 비워 둘 수 없습니다.");
    }

    // 비공개 채널이라 이름, 설명 없음
    Channel channel = channelRepository.save(new Channel(ChannelType.PRIVATE, null, null));

    // 비공개 채널의 모든 참가자들 정보를 담아 하나씩 저장
    for (UUID userId : privateChannelCreateRequest.participantIds()) {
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

    // Public 채널을 모두 가져옴
    List<Channel> publicChannels =
        channelRepository.findAll().stream()
            .filter(channel -> channel.getChannelType() == ChannelType.PUBLIC)
            .toList();
    // 사용자의 ReadStatus 를 확인해 Private 채널을 가져옴
    List<ReadStatus> readStatuses = readStatusRepository.findAllByUserId(userId);

    List<Channel> privateChannels =
        readStatuses.stream()
            .map(readStatus -> channelRepository.findById(readStatus.getChannelId()).get())
            .filter(channel -> channel.getChannelType() == ChannelType.PRIVATE)
            .toList();

    return Stream.concat(publicChannels.stream(), privateChannels.stream())
        .map(this::toDto)
        .toList();
  }

  @Override
  public ChannelDto update(UUID channelId, PublicChannelUpdateRequest publicChannelUpdateRequest) {
    Channel channel = findChannel(channelId);
    if (channel.getChannelType() == ChannelType.PRIVATE) {
      throw new IllegalArgumentException("비공개 채널은 변경할 수 없습니다.");
    }
    channel.update(
        channel.getChannelType(),
        publicChannelUpdateRequest.newName(),
        publicChannelUpdateRequest.newDescription());
    channelRepository.save(channel);
    return toDto(channel);
  }

  @Override
  public void delete(UUID channelId) {
    // 1. 채널 조회
    Channel channel = findChannel(channelId);
    // 2. 채널의 모든 메시지 삭제
    List<Message> messages = messageRepository.findAllByChannelId(channelId);
    for (Message message : messages) {
      messageRepository.deleteById(message.getId());
    }
    // 3. 채널의 모든 ReadStatus 삭제
    List<ReadStatus> readStatuses = readStatusRepository.findAllByChannelId(channelId);
    for (ReadStatus status : readStatuses) {
      readStatusRepository.deleteById(status.getId());
    }
    // 4. 채널 삭제
    channelRepository.deleteById(channelId);
  }

  @Override
  public Channel findChannel(UUID channelId) {
    return channelRepository
        .findById(channelId)
        .orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다. id=" + channelId));
  }

  public ChannelDto toDto(Channel channel) {
    Instant lastMessageAt =
        messageRepository.findAllByChannelId(channel.getId()).stream()
            .map(Message::getCreatedAt)
            .max(Comparator.naturalOrder())
            .orElse(null);
    // 비공개 채널이라면 해당 채널의 ReadStatus 를 가진 사람이 곧 사용자임
    List<UUID> participantIds =
        channel.getChannelType() == ChannelType.PRIVATE
            ? readStatusRepository.findAllByChannelId(channel.getId()).stream()
                .map(ReadStatus::getUserId)
                .toList()
            : List.of();
    return new ChannelDto(
        channel.getId(),
        channel.getChannelType(),
        channel.getChannelName(),
        channel.getChannelDesc(),
        participantIds,
        lastMessageAt);
  }
}
