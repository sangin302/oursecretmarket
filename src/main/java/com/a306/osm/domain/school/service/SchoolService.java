package com.a306.osm.domain.school.service;

import com.a306.osm.domain.school.dto.response.SchoolRankResponse;

public interface SchoolService {

    /**
     * 총 세금 기준 상위 10개 학교 순위를 조회합니다.
     *
     * @return 학교 순위 응답 DTO
     */
    SchoolRankResponse getSchoolRanking();
}
