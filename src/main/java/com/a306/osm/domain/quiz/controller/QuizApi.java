package com.a306.osm.domain.quiz.controller;

import com.a306.osm.domain.auth.model.CustomUserDetails;
import com.a306.osm.domain.quiz.dto.request.QuizHistoriesRequest;
import com.a306.osm.domain.quiz.dto.request.QuizResultsRequest;
import com.a306.osm.domain.quiz.dto.response.DailyQuizResponse;
import com.a306.osm.domain.quiz.dto.response.QuizHistoriesResponse;
import com.a306.osm.domain.quiz.dto.response.QuizResultsResponse;
import com.a306.osm.global.config.swagger.annotation.ApiInternalServerError;
import com.a306.osm.global.config.swagger.annotation.ApiUnauthorizedError;
import com.a306.osm.global.dto.response.BaseResponse;
import com.a306.osm.global.dto.response.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;

@ApiUnauthorizedError
@ApiInternalServerError
@Tag(name = "Quiz API", description = "퀴즈 관련 API")
public interface QuizApi {

    @Operation(
            summary = "일일 퀴즈 조회",
            description = "오늘의 퀴즈 10문제를 조회합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "일일 퀴즈 조회 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = DailyQuizResponse.class),
                            examples = @ExampleObject(name = "DailyQuizSuccess", summary = "일일 퀴즈 조회 성공 예시", value = """
                                    {
                                      "code": "DAILY_QUIZ_SUCCESS",
                                      "message": "일일 퀴즈 조회가 완료되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "quizzes": [
                                          {
                                            "quizId": 17,
                                            "question": "GDP는 OOOOO의 영어 약자이다.",
                                            "type": "SUBJECTIVE",
                                            "ssal": 10000,
                                            "answer": "국내총생산",
                                            "choiceList": null,
                                            "explanation": "GDP는 국내총생산의 영어 약자입니다.",
                                            "news": {
                                              "newsId": 1,
                                              "title": "경제 성장률 발표",
                                              "body": "올해 경제 성장률이 발표되었습니다. 어쩌구 저쩌구 ...",
                                              "summary": "올해 경제 성장률이 발표되었습니다.",
                                              "newsUrl": "https://news.example.com/article/1",
                                              "imageURL": "https://news.image.com/as12V5Fza",
                                              "newsDate": "2025-01-01T00:00:00Z"
                                            }
                                          }
                                        ],
                                        "totalQuizzes": 10
                                      },
                                      "timestamp": "2025-09-11T12:00:00Z"
                                    }
                                    """
                            )))
            }
    )
    ResponseEntity<? extends BaseResponse> getDailyQuiz(
            @AuthenticationPrincipal final CustomUserDetails userDetails
    );

    @Operation(
            summary = "퀴즈 결과 제출",
            description = "풀이한 퀴즈 10문제의 결과를 제출합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "퀴즈 제출 결과",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = QuizResultsRequest.class),
                            examples = @ExampleObject(name = "QuizSubmitRequest", summary = "퀴즈 제출 요청 예시", value = """
                                    {
                                      "results": [
                                        {
                                          "quizId": 61,
                                          "quizAnswer": "대출 규제",
                                          "userAnswer": "대출 규제",
                                          "boolCorrect": true,
                                          "earnedSsal": 10000
                                        },
                                        {
                                          "quizId": 52,
                                          "quizAnswer": "투자심리 개선",
                                          "userAnswer": "투자심리 위축",
                                          "boolCorrect": false,
                                          "earnedSsal": 0
                                        },
                                        {
                                          "quizId": 6,
                                          "quizAnswer": "주택 공급 부족과 집값 급등",
                                          "userAnswer": "주택 공급 부족과 집값 급등",
                                          "boolCorrect": true,
                                          "earnedSsal": 10000
                                        },
                                        {
                                          "quizId": 36,
                                          "quizAnswer": "1",
                                          "userAnswer": "1",
                                          "boolCorrect": true,
                                          "earnedSsal": 5000
                                        },
                                        {
                                          "quizId": 58,
                                          "quizAnswer": "1",
                                          "userAnswer": "3",
                                          "boolCorrect": false,
                                          "earnedSsal": 0
                                        },
                                        {
                                          "quizId": 30,
                                          "quizAnswer": "1",
                                          "userAnswer": "1",
                                          "boolCorrect": true,
                                          "earnedSsal": 5000
                                        },
                                        {
                                          "quizId": 18,
                                          "quizAnswer": "1",
                                          "userAnswer": "2",
                                          "boolCorrect": false,
                                          "earnedSsal": 0
                                        },
                                        {
                                          "quizId": 43,
                                          "quizAnswer": "수익성 제고",
                                          "userAnswer": "수익성 제고",
                                          "boolCorrect": true,
                                          "earnedSsal": 10000
                                        },
                                        {
                                          "quizId": 8,
                                          "quizAnswer": "4",
                                          "userAnswer": "4",
                                          "boolCorrect": true,
                                          "earnedSsal": 5000
                                        },
                                        {
                                          "quizId": 44,
                                          "quizAnswer": "포괄적 주식교환",
                                          "userAnswer": "포괄적 주식교환",
                                          "boolCorrect": true,
                                          "earnedSsal": 10000
                                        }
                                      ]
                                    }
                                    """
                            ))
            ),
            responses = {
                    @ApiResponse(responseCode = "200", description = "퀴즈 제출 성공", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = QuizResultsResponse.class),
                            examples = @ExampleObject(name = "QuizSubmitSuccess", summary = "퀴즈 제출 성공 예시", value = """
                                    {
                                      "code": "QUIZ_SUBMIT_SUCCESS",
                                      "message": "퀴즈 결과가 제출되었습니다.",
                                      "status": 200,
                                      "data": {
                                        "totalEarnedSsal": 70000,
                                        "taxAmount": 10500,
                                        "taxBracket": "BRACKET_4",
                                        "correctCount": 7,
                                        "totalCount": 10
                                      },
                                      "timestamp": "2025-09-25T15:43:20.344Z"
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "QuizValidationFail", summary = "퀴즈 제출 유효성 검증 실패 예시", value = """
                                    {
                                      "code": "VALIDATION_FAILED",
                                      "message": "입력값이 유효하지 않습니다.",
                                      "status": 400,
                                      "timestamp": "2025-09-11T12:31:00Z",
                                      "data": {
                                        "path": "/api/quiz/submit",
                                        "errors": [
                                          {
                                            "field": "results",
                                            "code": "QUIZ_RESULTS_SIZE_INVALID",
                                            "reason": "퀴즈 결과는 반드시 10개여야 합니다.",
                                            "rejectedValue": null
                                          }
                                        ]
                                      }
                                    }
                                    """
                            ))),
                    @ApiResponse(responseCode = "404", description = "퀴즈를 찾을 수 없음", content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "QuizNotFound", summary = "퀴즈 존재하지 않음 예시", value = """
                                    {
                                      "code": "QUIZ_NOT_FOUND",
                                      "message": "퀴즈가 존재하지 않습니다.",
                                      "status": 404,
                                      "timestamp": "2025-09-11T12:32:00Z"
                                    }
                                    """
                            )))
            }
    )
    ResponseEntity<? extends BaseResponse> submitQuiz(
            @Valid @RequestBody QuizResultsRequest request,
            @AuthenticationPrincipal final CustomUserDetails userDetails
    );

    @Operation(
            summary = "퀴즈 히스토리 조회",
            description = "사용자의 일별 퀴즈 풀이 이력을 페이지네이션으로 조회합니다. " +
                    "fromDate와 toDate를 통해 기간 필터링이 가능합니다.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "퀴즈 히스토리 조회 성공",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = QuizHistoriesResponse.class),
                                    examples = {
                                            @ExampleObject(name = "QuizHistoriesDefault",
                                                    summary = "기본 조회 성공 예시",
                                                    value = """
                                                            {
                                                              "code": "QUIZ_HISTORIES_SUCCESS",
                                                              "message": "퀴즈 히스토리 조회가 완료되었습니다.",
                                                              "status": 200,
                                                              "data": {
                                                                "displayFromDate": "2025-09-23",
                                                                "displayToDate": "2025-09-23",
                                                                "dailySummaries": [
                                                                  {
                                                                    "solvedAt": "2025-09-23",
                                                                    "totalScore": 100
                                                                  }
                                                                ],
                                                                "pagination": {
                                                                  "currentPage": 1,
                                                                  "pageSize": 10,
                                                                  "totalElements": 1,
                                                                  "totalPages": 1,
                                                                  "hasNext": false,
                                                                  "hasPrevious": false
                                                                }
                                                              },
                                                              "timestamp": "2025-09-23T06:03:02.170Z"
                                                            }
                                                            """
                                            ),
                                            @ExampleObject(name = "QuizHistoriesWithFilter",
                                                    summary = "기간 지정 조회 성공 예시",
                                                    value = """
                                                            {
                                                              "code": "QUIZ_HISTORIES_SUCCESS",
                                                              "message": "퀴즈 히스토리 조회가 완료되었습니다.",
                                                              "status": 200,
                                                              "data": {
                                                                "displayFromDate": "2025-09-20",
                                                                "displayToDate": "2025-09-23",
                                                                "dailySummaries": [
                                                                  {
                                                                    "solvedAt": "2025-09-23",
                                                                    "totalScore": 100
                                                                  }
                                                                ],
                                                                "pagination": {
                                                                  "currentPage": 1,
                                                                  "pageSize": 10,
                                                                  "totalElements": 1,
                                                                  "totalPages": 1,
                                                                  "hasNext": false,
                                                                  "hasPrevious": false
                                                                }
                                                              },
                                                              "timestamp": "2025-09-23T06:01:45.068Z"
                                                            }
                                                            """
                                            ),
                                            @ExampleObject(name = "QuizHistoriesEmpty",
                                                    summary = "조회 결과 없음",
                                                    value = """
                                                            {
                                                              "code": "QUIZ_HISTORIES_SUCCESS",
                                                              "message": "퀴즈 히스토리 조회가 완료되었습니다.",
                                                              "status": 200,
                                                              "data": {
                                                                "displayFromDate": null,
                                                                "displayToDate": null,
                                                                "dailySummaries": [],
                                                                "pagination": {
                                                                  "currentPage": 1,
                                                                  "pageSize": 10,
                                                                  "totalElements": 0,
                                                                  "totalPages": 0,
                                                                  "hasNext": false,
                                                                  "hasPrevious": false
                                                                }
                                                              },
                                                              "timestamp": "2025-09-23T06:03:33.513Z"
                                                            }
                                                            """
                                            )
                                    })),
                    @ApiResponse(responseCode = "400", description = "입력값 유효성 검증 실패",
                            content = @Content(mediaType = "application/json",
                                    schema = @Schema(implementation = ErrorResponse.class),
                                    examples = @ExampleObject(name = "QuizHistoriesValidationFail",
                                            summary = "잘못된 입력값",
                                            value = """
                                                    {
                                                      "code": "VALIDATION_FAILED",
                                                      "message": "입력값이 유효하지 않습니다.",
                                                      "status": 400,
                                                      "timestamp": "2025-09-23T06:10:00Z",
                                                      "data": {
                                                        "path": "/api/quiz/histories",
                                                        "errors": [
                                                          {
                                                            "field": "page",
                                                            "code": "PAGE_TOO_SMALL",
                                                            "reason": "페이지 번호는 1 이상이어야 합니다.",
                                                            "rejectedValue": 0
                                                          }
                                                        ]
                                                      }
                                                    }
                                                    """
                                    )))
            }
    )
    @GetMapping("/histories")
    ResponseEntity<? extends BaseResponse> getQuizHistories(
            @AuthenticationPrincipal final CustomUserDetails userDetails,
            @Valid QuizHistoriesRequest request
    );
}
