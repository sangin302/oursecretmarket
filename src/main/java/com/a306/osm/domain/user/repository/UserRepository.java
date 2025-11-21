package com.a306.osm.domain.user.repository;

import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Integer> {

    @Query("SELECT u FROM User u JOIN FETCH u.school s WHERE u.id = :userId")
    Optional<User> findUserWithSchoolById(@Param("userId") Integer userId);

    boolean existsByEmail(String email);

    boolean existsByNickname(String nickname);

    Optional<User> findByEmail(String email);

    Optional<User> findByUuid(UUID uuid);

    Optional<User> findByProviderAndProviderId(Provider provider, String providerId);
}
