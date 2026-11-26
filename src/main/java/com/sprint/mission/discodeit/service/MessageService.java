package com.sprint.mission.discodeit.service;

import com.sprint.mission.discodeit.entity.Message;

import java.util.List;

public interface MessageService {
    Message create();

    Message findById();

    List<Message> findByAll();

    Message update();

    void delete();
}
