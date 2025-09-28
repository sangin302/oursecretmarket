package com.a306.osm.domain.quiz.controller.Impl;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.quiz.controller.QuizApi;
import com.a306.osm.domain.quiz.dto.request.QuizHistoriesRequest;
import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
import com.a306.osm.domain.quiz.dto.response.DailyQuizResponse;
import com.a306.osm.domain.quiz.dto.response.QuizHistoriesResponse;
import com.a306.osm.domain.quiz.dto.response.QuizResultsResponse;
import com.a306.osm.domain.quiz.service.QuizService;
import com.a306.osm.global.constants.SuccessCode;
import com.a306.osm.global.dto.response.ApiResponseFactory;
import com.a306.osm.global.dto.response.BaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

        Integer userId = userDetails.getUserId();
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
        QuizResultsResponse response = quizService.submitQuizResults(request, userDetails.getUser());
        return ApiResponseFactory.success(SuccessCode.QUIZ_SUBMIT_SUCCESS, response);
    }

    @Override
    @GetMapping("/histories")
    public ResponseEntity<? extends BaseResponse> getQuizHistories(
            @AuthenticationPrincipal final CustomUserDetails userDetails,
            @Valid QuizHistoriesRequest request
    ) {
        QuizHistoriesResponse response = quizService.getQuizHistories(userDetails.getUser(), request);
        return ApiResponseFactory.success(SuccessCode.QUIZ_HISTORIES_SUCCESS, response);
    }
}
