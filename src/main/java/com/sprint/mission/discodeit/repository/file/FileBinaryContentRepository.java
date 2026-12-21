package com.sprint.mission.discodeit.repository.file;

import com.sprint.mission.discodeit.entity.BinaryContent;
import com.sprint.mission.discodeit.repository.BinaryContentRepository;
import com.sprint.mission.discodeit.util.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.*;

@Repository
@ConditionalOnProperty(name = "discodeit.repository.type", havingValue = "file")
public class FileBinaryContentRepository implements BinaryContentRepository {
    private final FileRepository<BinaryContent> repository;

    public FileBinaryContentRepository(
            @Value("${discodeit.repository.file-directory:data}") String rootDir
    ){
        this.repository = new FileRepository<BinaryContent>(Path.of(System.getProperty("user.dir"), rootDir, "BinaryContents"));
    }

    @Override
    public BinaryContent save(BinaryContent binaryContent){
        repository.save(binaryContent.getId(), binaryContent);

        return binaryContent;
    }

    @Override
    public Optional<BinaryContent> findById(UUID id){
        if (!repository.isExists(id))
            return Optional.empty();

        return Optional.ofNullable(repository.findById(id));
    }

    @Override
    public List<BinaryContent> findAll(){
        return new ArrayList<>(repository.findAll());
    }

    @Override
    public void delete(UUID id){
        repository.delete(id);
    }
}
