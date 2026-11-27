package com.sprint.mission.discodeit.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class FileRepository<T> {
    private final Path directory;

    public FileRepository(Path directory)
    {
        this.directory = directory;
        init();
    }

    private Path getFilePath (UUID id)
    {
        return directory.resolve(id + ".ser");
    }


    private void init()
    {
        if (!Files.exists(directory))
        {
            try {
                Files.createDirectories(directory);
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private T read (Path file)
    {
        try (FileInputStream fis = new FileInputStream(file.toFile());
             ObjectInputStream ois = new ObjectInputStream(fis))
        {
            Object data = ois.readObject();

            return (T) data;

        } catch (IOException | ClassNotFoundException e)
        {
            throw new RuntimeException(e);
        }
    }

    public T findById(UUID id)
    {
        return read(getFilePath(id));
    }

    public boolean isExists (UUID id) {
        return Files.exists(getFilePath(id));
    }

    public void save(UUID id, T data)
    {
        try (FileOutputStream fos = new FileOutputStream(getFilePath(id).toFile());
             ObjectOutputStream oos = new ObjectOutputStream(fos))
        {
            oos.writeObject(data);
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    public List<T> findAll ()
    {
        if (!Files.exists(directory))
            return new ArrayList<>();

        try
                (Stream<Path> stream = Files.list(directory))
        {
            return stream
                    .filter(path -> path.toString().endsWith(".ser"))
                    .map(this::read)
                    .toList();

        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    public void delete (UUID id)
    {
        try
        {
            Files.deleteIfExists(getFilePath(id));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }




}
