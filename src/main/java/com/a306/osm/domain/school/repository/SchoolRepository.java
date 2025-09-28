package com.a306.osm.domain.school.repository;

import com.a306.osm.domain.school.entity.School;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SchoolRepository extends JpaRepository<School, Integer> {

    Optional<School> findByName(String name);

    List<School> findByNameContaining(String name);

    /**
     * 총 세금(totalTax) 기준으로 학교 순위를 조회합니다.
     * 
     * @param pageable 페이징 정보 (상위 10개 조회용)
     * @return 세금 높은 순으로 정렬된 학교 목록
     */
    @Query("SELECT s FROM School s ORDER BY s.totalTax DESC")
    List<School> findTopSchoolsByTotalTax(Pageable pageable);
}
