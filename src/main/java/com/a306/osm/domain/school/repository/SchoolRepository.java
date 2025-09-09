package com.a306.osm.domain.school.repository;

import com.a306.osm.domain.school.entity.School;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SchoolRepository extends JpaRepository<School, Integer> {

    Optional<School> findByName(String name);

    List<School> findByNameContaining(String name);
}
