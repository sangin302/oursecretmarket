package com.a306.osm.domain.school.service.impl;

import com.a306.osm.domain.school.dto.response.SchoolRankResponse;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.school.mapper.SchoolMapper;
import com.a306.osm.domain.school.repository.SchoolRepository;
import com.a306.osm.domain.school.service.SchoolService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SchoolServiceImpl implements SchoolService {

    private static final String LOG_PREFIX = "[SchoolService]";
    private static final int TOP_SCHOOL_LIMIT = 10;

    private final SchoolRepository schoolRepository;
    private final SchoolMapper schoolMapper;

    @Override
    public SchoolRankResponse getSchoolRanking() {
        log.debug("{} 학교 순위 조회 요청", LOG_PREFIX);

        List<School> topSchools = schoolRepository.findTopSchoolsByTotalTax(
                PageRequest.of(0, TOP_SCHOOL_LIMIT));

        log.debug("{} 학교 순위 조회 완료: 조회된 학교 수={}", LOG_PREFIX, topSchools.size());

        return schoolMapper.toSchoolRankResponse(topSchools);
    }
}
