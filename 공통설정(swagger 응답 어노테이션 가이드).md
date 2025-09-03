# Contents

## 1. 도입 배경

## 2. 구조 설명

## 3. 사용 방법

## 4. 관련 코드

## 5. 해당 경험 정리한 블로그

---

# 1. 도입 배경

- 기존에는 모든 API 메서드마다 `@ApiResponse`를 반복 작성해야 했음
- 중복이 많고, 일관성 유지가 어려움
- 공통 오류 응답(401, 500 등)은 어노테이션으로 추출해 **재사용 가능하게 개선**

---

# 2. 구조 설명

## 2.1. SwaggerConfig

- JWT 보안 스키마 등록 (`Bearer Token`)
- 서버 URL (local/test/prod) 등록
- API 공통 정보(title, version 등) 등록

## 2.2. 커스텀 에러 어노테이션

- `@ApiInternalServerError`
    - `500` 서버 내부 오류 예시를 자동 등록
- `@ApiUnauthorizedError`
    - `401` 인증 실패/토큰 오류 예시를 자동 등록

모든 API에 동일한 **예시(JSON)**, **스키마(ErrorResponse)**를 붙일 수 있음

문서화 품질 ↑, 중복 ↓

---

# 3. 사용 방법

## 3.1. 성공 응답 (직접 작성)

성공 응답은 API마다 `data` 구조가 다르므로, 각 메서드에서 **직접 작성**해야 함.

```java
@Operation(
    summary = "3단계 - 리뷰 최종 등록",
    description = "에셋 결과와 설명, 메뉴 ID들을 포함해 리뷰를 최종 등록합니다.",
    responses = {
        @ApiResponse(
            responseCode = "200",
            description = "리뷰 최종 등록 성공",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ReviewFinalizeResponse.class),
                examples = @ExampleObject(
                    name = "ReviewFinalizeSuccess",
                    summary = "리뷰 최종 등록 성공 응답 예시",
                    value = """
                            {
                              "code": "REVIEW_REGISTERED",
                              "message": "리뷰가 성공적으로 등록되었습니다.",
                              "status": 200,
                              "data": {
                                "reviewId": 123
                              },
                              "timestamp": "2025-07-25T15:15:00Z"
                            }
                            """
                )
            )
        )
    }
)

```

## 3.2. 실패 응답 (공통 어노테이션 활용)

- `@ApiUnauthorizedError` → 인증 실패(401) 자동 문서화
- `@ApiInternalServerError` → 서버 오류(500) 자동 문서화

```java
@ApiUnauthorizedError
@ApiInternalServerError
@PreAuthorize("hasAuthority('EATER')")
@PostMapping("/finalize")
public ResponseEntity<BaseResponse> finalizeReview(
        @Valid @RequestBody final ReviewFinalizeRequest request,
        @AuthenticationPrincipal final String email
) {
    ReviewFinalizeResponse response = reviewService.finalizeReview(request, email);
    return ApiResponseFactory.success(SuccessCode.REVIEW_REGISTERED, response);
}

```

---

## 3.3. 정리

- **성공 응답** → 각 API에서 직접 작성 (데이터 구조가 다름)
- **실패 응답(공통)** → 어노테이션(`@ApiUnauthorizedError`, `@ApiInternalServerError`)으로 재사용
- **SwaggerConfig** → 인증/서버 환경/메타 정보 설정 담당

---

# 4. 관련 코드

[global(swagger).zip](attachment:e8aed68a-9b2b-4624-bd07-7791a4ce6008:global(swagger).zip)

---

# 5. 해당 경험 정리한 블로그

[Swagger-문서화-개선기](https://gonagi.pages.dev/Project/TripMate/troubleshooting/Swagger-%EB%AC%B8%EC%84%9C%ED%99%94-%EA%B0%9C%EC%84%A0%EA%B8%B0)
