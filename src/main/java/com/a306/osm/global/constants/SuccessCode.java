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
    EMAIL_AVAILABLE("EMAIL_AVAILABLE", "사용 가능한 이메일입니다.", HttpStatus.OK.value()),
    NICKNAME_AVAILABLE("NICKNAME_AVAILABLE", "사용 가능한 닉네임입니다.", HttpStatus.OK.value()),
    SCHOOL_SEARCH_SUCCESS("SCHOOL_SEARCH_SUCCESS", "검색된 학교 목록입니다.", HttpStatus.OK.value()),
    USER_SIGNUP("USER_SIGNUP", "회원가입이 완료되었습니다.", HttpStatus.CREATED.value()),
    PROFILE_GET("PROFILE_GET", "회원 조회를 성공했습니다.", HttpStatus.OK.value()),
    USERS_SUMMARY_SUCCESS("USERS_SUMMARY_SUCCESS", "회원 정보 요약 조회가 완료되었습니다.", HttpStatus.OK.value()),

    // 로그인 / 권한
    SIGN_IN_SUCCESS("SIGN_IN_SUCCESS", "로그인에 성공했습니다.", HttpStatus.OK.value()),
    TOKEN_REFRESHED("TOKEN_REFRESHED", "토큰이 갱신되었습니다.", HttpStatus.OK.value()),
    SIGN_OUT_SUCCESS("SIGN_OUT_SUCCESS", "로그아웃이 완료되었습니다.", HttpStatus.OK.value()),
    WITHDRAWAL_SUCCESS("WITHDRAWAL_SUCCESS", "회원 탈퇴가 완료되었습니다.", HttpStatus.OK.value()),

    // 퀴즈
    QUIZ_START_SUCCESS("QUIZ_START_SUCCESS", "퀴즈를 시작합니다.", HttpStatus.OK.value()),
    QUIZ_SUBMIT_SUCCESS("QUIZ_SUBMIT_SUCCESS", "퀴즈 결과가 제출되었습니다.", HttpStatus.OK.value()),
    QUIZ_HISTORIES_SUCCESS("QUIZ_HISTORIES_SUCCESS", "퀴즈 히스토리 조회가 완료되었습니다.", HttpStatus.OK.value()),
    QUIZ_RECORD_SUCCESS("QUIZ_RECORD_SUCCESS", "퀴즈 점수 기록 조회가 완료되었습니다.", HttpStatus.OK.value()),
    QUIZ_STREAK_SUCCESS("QUIZ_STREAK_SUCCESS", "매일 퀴즈 연속 풀이 기록 조회가 완료되었습니다.", HttpStatus.OK.value()),

    // 상품
    PRODUCT_CREATE_SUCCESS("PRODUCT_CREATE_SUCCESS", "상품이 성공적으로 등록되었습니다.", HttpStatus.CREATED.value()),
    MANITO_CREATE_SUCCESS("MANITO_CREATE_SUCCESS", "마니또가 성공적으로 등록되었습니다.", HttpStatus.CREATED.value()),
    PRODUCT_LIST_SUCCESS("PRODUCT_LIST_SUCCESS", "상품 목록을 성공적으로 조회했습니다.", HttpStatus.OK.value()),
    PRODUCT_SEARCH_SUCCESS("PRODUCT_SEARCH_SUCCESS", "상품 검색을 성공적으로 완료했습니다.", HttpStatus.OK.value()),
    PRODUCT_DETAIL_SUCCESS("PRODUCT_DETAIL_SUCCESS", "상품 상세 정보를 성공적으로 조회했습니다.", HttpStatus.OK.value()),
    PRODUCT_UPDATE_SUCCESS("PRODUCT_UPDATE_SUCCESS", "상품이 성공적으로 수정되었습니다.", HttpStatus.OK.value()),
    PRODUCT_DELETE_SUCCESS("PRODUCT_DELETE_SUCCESS", "상품이 성공적으로 삭제되었습니다.", HttpStatus.OK.value()),
    SIMILAR_PRODUCTS_SUCCESS("SIMILAR_PRODUCTS_SUCCESS", "유사 품목 조회가 완료되었습니다.", HttpStatus.OK.value()),
    CATEGORY_LIST_SUCCESS("CATEGORY_LIST_SUCCESS", "카테고리 목록을 성공적으로 조회했습니다.", HttpStatus.OK.value()),
    DEPOSIT_LIST_SUCCESS("DEPOSIT_LIST_SUCCESS", "예치금 목록을 성공적으로 조회했습니다.", HttpStatus.OK.value()),

    // 예치금
    DEPOSIT_CREATE_SUCCESS("DEPOSIT_CREATE_SUCCESS", "예치금이 등록되었습니다.", HttpStatus.CREATED.value()),
    DEPOSIT_CANCEL_SUCCESS("DEPOSIT_CANCEL_SUCCESS", "예치금이 취소되었습니다.", HttpStatus.OK.value()),
    DEPOSIT_COMPLETE_SUCCESS("DEPOSIT_COMPLETE_SUCCESS", "거래가 성공적으로 체결되었습니다.", HttpStatus.OK.value()),


    // 거래 API
    TRADE_LIST_SUCCESS("TRADE_LIST_SUCCESS", "거래 내역을 성공적으로 조회했습니다.", HttpStatus.OK.value()),
    TAX_HISTORY_SUCCESS("TAX_HISTORY_SUCCESS", "세금 내역 조회를 성공했습니다.", HttpStatus.OK.value()),

    // 댓글
    COMMENT_LIST_SUCCESS("COMMENT_LIST_SUCCESS", "댓글 목록을 성공적으로 조회했습니다.", HttpStatus.OK.value()),
    COMMENT_CREATE_SUCCESS("COMMENT_CREATE_SUCCESS", "댓글이 성공적으로 작성되었습니다.", HttpStatus.CREATED.value()),
    COMMENT_UPDATE_SUCCESS("COMMENT_UPDATE_SUCCESS", "댓글이 성공적으로 수정되었습니다.", HttpStatus.OK.value()),
    COMMENT_DELETE_SUCCESS("COMMENT_DELETE_SUCCESS", "댓글이 성공적으로 삭제되었습니다.", HttpStatus.OK.value()),

    // 광고
    ADVERTISEMENT_PRODUCT_LIST_SUCCESS("ADVERTISEMENT_PRODUCT_LIST_SUCCESS", "광고 상품 조회가 완료되었습니다.",
            HttpStatus.OK.value()),

    // 알림
    NOTIFICATION_LIST_SUCCESS("NOTIFICATION_LIST_SUCCESS", "알림 목록을 성공적으로 조회했습니다.", HttpStatus.OK.value()),
    NOTIFICATION_MARK_READ_SUCCESS("NOTIFICATION_MARK_READ_SUCCESS", "알림이 성공적으로 읽음 처리되었습니다.", HttpStatus.OK.value()),
    ALL_NOTIFICATIONS_MARK_READ_SUCCESS("ALL_NOTIFICATIONS_MARK_READ_SUCCESS", "모든 알림이 성공적으로 읽음 처리되었습니다.",
            HttpStatus.OK.value()),
    UNREAD_NOTIFICATION_COUNT_SUCCESS("UNREAD_NOTIFICATION_COUNT_SUCCESS", "읽지 않은 알림 개수를 성공적으로 조회했습니다.",
            HttpStatus.OK.value()),
    NOTIFICATION_CREATE_SUCCESS("NOTIFICATION_CREATE_SUCCESS", "알림이 성공적으로 생성되었습니다.", HttpStatus.CREATED.value()),
    SSE_CONNECTION_SUCCESS("SSE_CONNECTION_SUCCESS", "실시간 알림 연결이 성공적으로 생성되었습니다.", HttpStatus.OK.value()),


    // 뉴스
    NEWS_SEARCH_SUCCESS("NEWS_SEARCH_SUCCESS", "뉴스 제공이 완료되었습니다.", HttpStatus.OK.value()),
    NEWS_CATEGORY_SEARCH_SUCCESS("NEWS_CATEGORY_SEARCH_SUCCESS", "카테고리에 대한 뉴스 제공이 완료되었습니다.", HttpStatus.OK.value()),
    RECENT_NEWS_SUCCESS("RECENT_NEWS_SUCCESS", "6개의 오늘 경제/금융 뉴스 제공이 완료되었습니다.", HttpStatus.OK.value()),
    FAVORITES_SEARCH_SUCCESS("FAVORITES_SEARCH_SUCCESS", "뉴스 즐겨찾기 목록 조회가 완료되었습니다.", HttpStatus.OK.value()),

    // 학교
    SCHOOL_RANK_SEARCH_SUCCESS("SCHOOL_RANK_SEARCH_SUCCESS", "검색된 학교 순위 목록입니다", HttpStatus.OK.value()),

    // FAQ
    CHATBOT_RESPONSE_SUCCESS("CHATBOT_RESPONSE_SUCCESS", "챗봇 응답이 성공적으로 생성되었습니다.", HttpStatus.OK.value()),

    // FastAPI 서버 연동 확인용 임시 성공 코드
    REQUEST_SUCCESS("REQUEST_SUCCESS", "요청이 성공적으로 처리되었습니다.", HttpStatus.OK.value());


    private final String code;
    private final String message;
    private final int status;

    /**
     * 주어진 이름으로 SuccessCode 조회하며, 존재하지 않으면 Optional.empty()를 반환한다.
     */
    public static Optional<SuccessCode> safeValueOf(final String name) {
        try {
            return Optional.of(SuccessCode.valueOf(name));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
