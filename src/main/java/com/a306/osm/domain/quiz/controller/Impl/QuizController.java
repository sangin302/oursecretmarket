package com.a306.osm.domain.quiz.controller.Impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.auth.service.CustomUserDetailsService;
import com.a306.osm.domain.quiz.controller.QuizApi;
import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
import com.a306.osm.domain.quiz.dto.response.DailyQuizResponse;
import com.a306.osm.domain.quiz.dto.response.QuizResultsResponse;
import com.a306.osm.domain.quiz.service.QuizService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/quizzes")
@RequiredArgsConstructor
@Slf4j
public class QuizController implements QuizApi {

    private static final String LOG_PREFIX = "[QuizController] ";

    private final QuizService quizService;

    @GetMapping("/daily")
    @Override
    public ResponseEntity<? extends BaseResponse> getDailyQuiz(
            @AuthenticationPrincipal final CustomUserDetails userDetails
    ) {
        log.debug(LOG_PREFIX + "일일 퀴즈 요청 - userDetails: {}", userDetails);
        Authentication authenticationPrincipal = SecurityContextHolder.getContext().getAuthentication();
        log.debug(LOG_PREFIX + "SecurityContext - authenticationPrincipal: {}", authenticationPrincipal);
        
        if (userDetails == null) {
            log.error(LOG_PREFIX + "UserDetails가 null입니다 - 인증 실패");
            throw new RuntimeException("인증 정보를 찾을 수 없습니다.");
        }

        Long userId = userDetails.getUserId();
        log.debug(LOG_PREFIX + "사용자 ID 추출 완료: {}", userId);
        
        DailyQuizResponse response = quizService.getDailyQuizzes(userId);
        log.info(LOG_PREFIX + "일일 퀴즈 조회 완료 - 사용자 ID: {}", userId);
        
        return ApiResponseFactory.success(SuccessCode.QUIZ_START_SUCCESS, response);
    }

    @PostMapping("/submit")
    @Override
    public ResponseEntity<? extends BaseResponse> submitQuiz(
            @Valid @RequestBody QuizResultsRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails
    ) {
        Long userId = userDetails.getUserId();
        QuizResultsResponse response = quizService.submitQuizResults(request, userId);
        return ApiResponseFactory.success(SuccessCode.QUIZ_SUBMIT_SUCCESS, response);
    }
}
