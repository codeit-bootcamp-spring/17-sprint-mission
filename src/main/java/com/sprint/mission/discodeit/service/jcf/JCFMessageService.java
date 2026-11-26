package com.sprint.mission.discodeit.service.jcf;

import com.sprint.mission.discodeit.entity.Message;
import com.sprint.mission.discodeit.service.MessageService;

import java.util.List;

public class JCFMessageService implements MessageService {
    private final List<Message> data;

    public JCFMessageService(List<Message> data)
    {
        this.data = data;
    }

    @Override
    public Message create()
    {
        throw new RuntimeException();
    }
    @Override
    public Message findById()
    {
        throw new RuntimeException();
    }
    @Override
    public List<Message> findByAll()
    {
        throw new RuntimeException();
    }

    @Override
    public Message update()
    {
        throw new RuntimeException();
    }
    @Override
    public void delete()
    {
        throw new RuntimeException();
    }
}
