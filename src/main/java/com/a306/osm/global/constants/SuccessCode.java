package com.a306.osm.global.constants;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@Getter
public enum SuccessCode {

    // 회원
    PROFILE_IMAGE_UPLOAD_READY("PROFILE_IMAGE_UPLOAD_READY", "프로필 이미지 업로드를 위한 URL이 준비되었습니다.", HttpStatus.OK.value()),
    EMAIL_AVAILABLE("EMAIL_AV1AILABLE", "사용 가능한 이메일입니다.", HttpStatus.OK.value()),
    NICKNAME_AVAILABLE("NICKNAME_AVAILABLE", "사용 가능한 닉네임입니다.", HttpStatus.OK.value()),
    SCHOOL_SEARCH_SUCCESS("SCHOOL_SEARCH_SUCCESS", "검색된 학교 목록입니다.", HttpStatus.OK.value()),
    USER_SIGNUP("USER_SIGNUP", "회원가입이 완료되었습니다.", HttpStatus.CREATED.value()),
    PROFILE_GET("PROFILE_GET", "회원 조회를 성공했습니다.", HttpStatus.OK.value()),

    // 로그인 / 권한
    SIGN_IN_SUCCESS("SIGN_IN_SUCCESS", "로그인에 성공했습니다.", HttpStatus.OK.value()),
    TOKEN_REFRESHED("TOKEN_REFRESHED", "토큰이 갱신되었습니다.", HttpStatus.OK.value()),
    SIGN_OUT_SUCCESS("SIGN_OUT_SUCCESS", "로그아웃이 완료되었습니다.", HttpStatus.OK.value()),
    WITHDRAWAL_SUCCESS("WITHDRAWAL_SUCCESS", "회원 탈퇴가 완료되었습니다.", HttpStatus.OK.value()),

    // 퀴즈
    QUIZ_START_SUCCESS("QUIZ_START_SUCCESS", "퀴즈를 시작합니다.", HttpStatus.OK.value()),
    QUIZ_SUBMIT_SUCCESS("QUIZ_SUBMIT_SUCCESS", "퀴즈 결과가 제출되었습니다.", HttpStatus.OK.value()),
    QUIZ_RECORD_SUCCESS("QUIZ_RECORD_SUCCESS", "퀴즈 점수 기록 조회가 완료되었습니다.", HttpStatus.OK.value()),
    QUIZ_STREAK_SUCCESS("QUIZ_STREAK_SUCCESS", "매일 퀴즈 연속 풀이 기록 조회가 완료되었습니다.", HttpStatus.OK.value());

    private final String code;
    private final String message;
    private final int status;

    /**
     * 주어진 이름으로 SuccessCode 조회하며, 존재하지 않으면 Optional.empty()를 반환한다.
     */
    public static Optional<?> safeValueOf(final String name) {
        try {
            return Optional.of(SuccessCode.valueOf(name));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
