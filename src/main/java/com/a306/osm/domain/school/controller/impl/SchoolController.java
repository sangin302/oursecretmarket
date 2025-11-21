package com.a306.osm.domain.school.controller.impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.school.controller.SchoolApi;
import com.a306.osm.domain.school.dto.response.SchoolRankResponse;
import com.a306.osm.domain.school.service.SchoolService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/schools")
@RequiredArgsConstructor
public class SchoolController implements SchoolApi {

    private final SchoolService schoolService;

    @Override
    @GetMapping("/rank")
    public ResponseEntity<? extends BaseResponse> getSchoolRanking(
            @AuthenticationPrincipal final CustomUserDetails userDetails) {
        SchoolRankResponse response = schoolService.getSchoolRanking();
        return ApiResponseFactory.success(SuccessCode.SCHOOL_RANK_SEARCH_SUCCESS, response);
    }
}
