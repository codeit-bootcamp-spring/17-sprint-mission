package com.sprint.mission.discodeit.repository;

import com.sprint.mission.discodeit.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {

  User save(User user);

  Optional<User> findById(UUID userId);

  List<User> findAll();

  boolean existsById(UUID userId);

  User deleteById(UUID userId);

  Optional<User> findByUsername(String username);

  boolean existsByUsername(String username);

  Optional<User> findByEmail(String email);

  boolean existsByEmail(String email);
}
