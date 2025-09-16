package com.a306.osm.domain.user.repository;

import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Integer> {

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);

    Optional<User> findByEmail(String email);

    Optional<User> findByUuid(UUID uuid);

    Optional<User> findByProviderAndProviderId(Provider provider, String providerId);
}
