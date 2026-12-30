package com.sprint.mission.discodeit.service.basic;

import com.sprint.mission.discodeit.dto.ChannelDto;
import com.sprint.mission.discodeit.dto.PublicChannelUpdateRequest;
import com.sprint.mission.discodeit.dto.PrivateChannelCreateRequest;
import com.sprint.mission.discodeit.dto.PublicChannelCreateRequest;
import com.sprint.mission.discodeit.entity.ChannelType;
import com.sprint.mission.discodeit.entity.Channel;
import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.entity.ReadStatus;
import com.sprint.mission.discodeit.repository.*;
import com.sprint.mission.discodeit.service.ChannelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Stream;

@RequiredArgsConstructor
@Service
public class BasicChannelService implements ChannelService {

    private final ChannelRepository channelRepository;
    private final ReadStatusRepository readStatusRepository;
    private final MessageRepository messageRepository;
    private final BinaryContentRepository binaryContentRepository;


    @Override
    public ChannelDto createPublic(PublicChannelCreateRequest req) {
        //서버의 모든 유저가 참여자
        Channel channel = channelRepository.save(new Channel(ChannelType.PUBLIC, req.name(), req.description()));
        return toDto(channel);
    }

    @Override
    public ChannelDto createPrivate(PrivateChannelCreateRequest req) {
        //참여자만 참가할 수 있음.
        Channel channel = channelRepository.save(new Channel(ChannelType.PRIVATE, null, null));
        for (UUID userId : req.participantIds()) {
            readStatusRepository.save(new ReadStatus(userId, channel.getId(), channel.getCreatedAt()));
        }
        return toDto(channel);
    }

    @Override
    public ChannelDto find(UUID id) {
        Channel channel =  channelRepository.findById(id).orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다: " + id));
        return toDto(channel);
    }

    @Override
    public List<ChannelDto> findAll() {
        //모든채널조회
        return channelRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<ChannelDto> findAllPublic() {
        //public만 조회
        return channelRepository.findAll().stream()
                .filter(x -> x.getType() == ChannelType.PUBLIC)
                .map(this::toDto)
                .toList();
    }

    @Override
    public List<ChannelDto> findAllByUserId(UUID userId) {
        //해당 유저가 볼 수 있는 채널만 조회
        return Stream.concat(
                findAllPublic().stream(),
                        readStatusRepository.findAllByUserId(userId).stream()
                                .map(ReadStatus::getChannelId)
                                .map(x -> channelRepository.findById(x).get())
                                .filter(x -> x.getType()==ChannelType.PRIVATE)
                                .map(this::toDto))
                                .toList();
    }

    @Override
    public ChannelDto update(PublicChannelUpdateRequest req, UUID channelId) {
        Channel channel = channelRepository.findById(channelId).orElseThrow(() -> new NoSuchElementException("채널을 찾을 수 없습니다: " + channelId));
        if(channel.getType() == ChannelType.PRIVATE){
            throw new IllegalStateException("Private 채널은 수정이 불가능합니다.");
        }
        if(req.newName() != null && !req.newName().isBlank() && !req.newName().equals(channel.getName())){
            channel.updateName(req.newName());
        }
        if(req.newDescription() != null && !req.newDescription().isBlank() && !req.newDescription().equals(channel.getDescription())){
            channel.updateDescription(req.newDescription());
        }
        return toDto(channelRepository.save(channel));
    }

    @Override
    public void delete(UUID id) {
        if(!channelRepository.existsId(id)) throw new NoSuchElementException("채널을 찾을 수 없습니다: " + id);
        messageRepository.findAllByChannelId(id).forEach(x -> x.getAttachmentIds().forEach(binaryContentRepository::deleteById));
        messageRepository.deleteByChannelId(id);
        readStatusRepository.deleteByChannelId(id);
        channelRepository.deleteById(id);
    }

    private ChannelDto toDto(Channel channel){
        Instant lastMessageAt = messageRepository.findAllByChannelId(channel.getId()).stream()
                .map(Message::getCreatedAt)
                .max(Comparator.naturalOrder())
                .orElse(null);
        List<UUID> userList = null;
        if(channel.getType() == ChannelType.PRIVATE){
            userList = readStatusRepository.findAllByChannelId(channel.getId()).stream()
                    .map(ReadStatus::getUserId)
                    .toList();
        }
        return ChannelDto.of(channel, lastMessageAt, userList);
    }
}
