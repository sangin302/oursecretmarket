package com.a306.osm.domain.quiz.service;

import com.a306.osm.domain.quiz.dto.request.QuizHistoriesRequest;
import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
import com.a306.osm.domain.quiz.dto.response.DailyQuizResponse;
import com.a306.osm.domain.quiz.dto.response.QuizHistoriesResponse;
import com.a306.osm.domain.quiz.dto.response.QuizResultsResponse;
import com.a306.osm.domain.user.entity.User;

public interface QuizService {

    /**
     * 일일 퀴즈 조회
     *
     * @param userId 현재 로그인한 사용자 ID
     * @return 일일 퀴즈 응답 데이터 (퀴즈 목록과 총 개수)
     */
    DailyQuizResponse getDailyQuizzes(Integer userId);

    /**
     * 퀴즈 결과 제출
     *
     * @param request 퀴즈 결과 요청 데이터
     * @param user 현재 로그인한 사용자 ID
     * @return 퀴즈 제출 결과 응답 데이터 (총 획득 쌀, 정답 수, 총 문제 수)
     */
    QuizResultsResponse submitQuizResults(QuizResultsRequest request, User user);

    /**
     * 퀴즈 히스토리 조회
     *
     * @param user 현재 로그인한 사용자
     * @param request 퀴즈 히스토리 요청 DTO (페이지, 사이즈, 날짜 범위)
     * @return 퀴즈 히스토리 응답 데이터
     */
    QuizHistoriesResponse getQuizHistories(User user, QuizHistoriesRequest request);

}
