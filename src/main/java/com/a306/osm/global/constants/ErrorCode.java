package com.a306.osm.global.constants;

import java.util.Optional;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@RequiredArgsConstructor
@Getter
public enum ErrorCode {

    // 공통 에러
    VALIDATION_ERROR("VALIDATION_ERROR", "입력값이 유효하지 않습니다.", HttpStatus.BAD_REQUEST.value()),
    BAD_REQUEST("BAD_REQUEST", "잘못된 요청입니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_FORMAT("INVALID_FORMAT", "요청 형식이 올바르지 않습니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_INPUT_VALUE("INVALID_INPUT_VALUE", "유효하지 않은 입력 값입니다.", HttpStatus.BAD_REQUEST.value()),
    METHOD_NOT_ALLOWED("METHOD_NOT_ALLOWED", "지원하지 않는 HTTP 메소드입니다.", HttpStatus.METHOD_NOT_ALLOWED.value()),
    INTERNAL_SERVER_ERROR("INTERNAL_SERVER_ERROR", "서버 오류가 발생했습니다. 잠시 후 다시 시도해주세요.",
            HttpStatus.INTERNAL_SERVER_ERROR.value()),
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "요청한 리소스를 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),

    // 회원 관련
    EMAIL_REQUIRED("EMAIL_REQUIRED", "이메일은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    EMAIL_DUPLICATED("EMAIL_DUPLICATED", "이미 사용 중인 이메일입니다.", HttpStatus.CONFLICT.value()),
    EMAIL_INVALID_FORMAT("EMAIL_INVALID_FORMAT", "유효하지 않은 이메일 형식입니다.", HttpStatus.BAD_REQUEST.value()),
    NICKNAME_REQUIRED("NICKNAME_REQUIRED", "닉네임은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    NICKNAME_DUPLICATED("NICKNAME_DUPLICATED", "이미 사용 중인 닉네임입니다.", HttpStatus.CONFLICT.value()),
    NICKNAME_INVALID_FORMAT("NICKNAME_INVALID_FORMAT", "유효하지 않은 닉네임 형식입니다.", HttpStatus.BAD_REQUEST.value()),
    SCHOOL_NAME_INVALID_FORMAT("SCHOOL_NAME_INVALID_FORMAT", "유효하지 않은 학교명 형식입니다.", HttpStatus.BAD_REQUEST.value()),
    SCHOOL_NAME_INVALID("SCHOOL_NAME_INVALID", "존재하지 않는 학교입니다. 검색 후 선택해주세요.", HttpStatus.BAD_REQUEST.value()),
    NAME_REQUIRED("NAME_REQUIRED", "이름은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    PASSWORD_REQUIRED("PASSWORD_REQUIRED", "비밀번호는 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    PASSWORD_CONFIRMED_REQUIRED("PASSWORD_CONFIRMED_REQUIRED", "비밀번호 확인은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    PASSWORD_TOO_SHORT("PASSWORD_TOO_SHORT", "비밀번호는 최소 8자 이상 작성해야 합니다.", HttpStatus.BAD_REQUEST.value()),
    PASSWORD_CONFIRMATION_MISMATCH("PASSWORD_CONFIRMATION_MISMATCH", "비밀번호가 일치하지 않습니다.",
            HttpStatus.BAD_REQUEST.value()),
    GRADE_OUT_OF_RANGE("GRADE_OUT_OF_RANGE", "학년은 1~3 사이여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    CLASS_INVALID_FORMAT("CLASS_INVALID_FORMAT", "반 정보는 숫자 또는 문자로 입력해야 합니다.", HttpStatus.BAD_REQUEST.value()),
    AGREE_PRIVACY_REQUIRED("AGREE_PRIVACY_REQUIRED", "개인정보 수집·이용 동의는 필수입니다.", HttpStatus.BAD_REQUEST.value()),
    AGREE_TERMS_REQUIRED("AGREE_TERMS_REQUIRED", "서비스 이용약관 동의는 필수입니다.", HttpStatus.BAD_REQUEST.value()),
    IMAGE_URL_INVALID("IMAGE_URL_INVALID", "유효하지 않은 이미지 URL입니다.", HttpStatus.BAD_REQUEST.value()),
    USER_NOT_FOUND("USER_NOT_FOUND", "요청한 유저 정보를 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),

    // 인증/인가 관련
    UNAUTHORIZED("UNAUTHORIZED", "인증이 필요합니다.", HttpStatus.UNAUTHORIZED.value()),
    INVALID_CREDENTIALS("INVALID_CREDENTIALS", "이메일 또는 비밀번호가 일치하지 않습니다.", HttpStatus.UNAUTHORIZED.value()),
    INVALID_TOKEN("INVALID_TOKEN", "토큰이 누락되었거나 형식이 잘못되었습니다.", HttpStatus.BAD_REQUEST.value()),
    REFRESH_TOKEN_INVALID("REFRESH_TOKEN_INVALID", "유효하지 않거나 만료된 리프레시 토큰입니다.", HttpStatus.UNAUTHORIZED.value()),
    INSTAGRAM_TOKEN_INVALID("KAKAO_TOKEN_INVALID", "유효하지 않은 카카오 토큰입니다.", HttpStatus.UNAUTHORIZED.value()),
    FORBIDDEN("FORBIDDEN", "접근 권한이 없습니다.", HttpStatus.FORBIDDEN.value()),

    // 리소스 관련
    NOT_FOUND("NOT_FOUND", "요청한 파일이 존재하지 않습니다.", HttpStatus.NOT_FOUND.value()),
    RESOURCE_NOT_FOUND("RESOURCE_NOT_FOUND", "요청한 리소스를 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),
    INVALID_STATUS("INVALID_STATUS", "유효하지 않은 상태값입니다.", HttpStatus.BAD_REQUEST.value()),
    IMAGE_TOO_LARGE("IMAGE_TOO_LARGE", "이미지 크기는 10MB 이하만 허용됩니다.", HttpStatus.BAD_REQUEST.value()),
    IMAGE_TOO_SMALL("IMAGE_TOO_SMALL", "이미지 크기는 1MB 이상 이어야만 허용됩니다.", HttpStatus.BAD_REQUEST.value()),

    // 비즈니스 로직 관련
    DUPLICATE_RESOURCE("DUPLICATE_RESOURCE", "이미 존재하는 리소스입니다.", HttpStatus.CONFLICT.value()),

    // 퀴즈 관련
    QUIZ_NOT_STARTED("QUIZ_NOT_STARTED", "퀴즈를 먼저 시작해주세요.", HttpStatus.BAD_REQUEST.value()),
    USER_INPUT_INVALID_LENGTH("USER_INPUT_INVALID_LENGTH", "답변은 최소 1자에서 최대 50자 이내여야 합니다.",
            HttpStatus.BAD_REQUEST.value()),
    USER_INPUT_BLANK("USER_INPUT_BLANK", "답변은 공백만 입력할 수 없습니다.", HttpStatus.BAD_REQUEST.value()),
    QUIZ_NOT_FOUND("QUIZ_NOT_FOUND", "퀴즈가 존재하지 않습니다.", HttpStatus.NOT_FOUND.value()),
    QUIZ_ALREADY_TAKEN("QUIZ_ALREADY_TAKEN", "오늘 이미 퀴즈를 풀었습니다.", HttpStatus.CONFLICT.value()),
    QUIZ_ALREADY_SUBMITTED("QUIZ_ALREADY_SUBMITTED", "이미 제출된 퀴즈입니다.", HttpStatus.CONFLICT.value()),
    QUIZ_RESULTS_SIZE_INVALID("QUIZ_RESULTS_SIZE_INVALID", "퀴즈 결과는 반드시 10개여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    QUIZ_EARNED_SSAL_INVALID("QUIZ_EARNED_SSAL_INVALID", "획득한 쌀 점수가 올바르지 않습니다.", HttpStatus.BAD_REQUEST.value()),
    QUIZ_INSUFFICIENT_AVAILABLE("QUIZ_INSUFFICIENT_AVAILABLE", "풀 수 있는 퀴즈가 10개 미만입니다.", HttpStatus.BAD_REQUEST.value()),

    // 파일 처리 관련
    FILE_NOT_FOUND("FILE_NOT_FOUND", "해당 파일이 존재하지 않습니다.", HttpStatus.NOT_FOUND.value()),
    FILE_READ_ERROR("FILE_READ_ERROR", "해당 파일을 읽을 수 없습니다", HttpStatus.INTERNAL_SERVER_ERROR.value()),
    FILE_UPLOAD_ERROR("FILE_UPLOAD_ERROR", "파일 업로드에 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR.value()),
    FILE_DOWNLOAD_ERROR("FILE_DOWNLOAD_ERROR", "파일 다운로드에 실패했습니다.", HttpStatus.INTERNAL_SERVER_ERROR.value()),
    INVALID_FILE_TYPE("INVALID_FILE_TYPE", "지원하지 않는 파일 형식입니다.", HttpStatus.BAD_REQUEST.value()),
    FILE_SIZE_EXCEEDED("FILE_SIZE_EXCEEDED", "파일 크기가 제한을 초과했습니다.", HttpStatus.BAD_REQUEST.value()),
    IMAGES_REQUIRED("IMAGES_REQUIRED_ERROR", "이미지 사이즈를 확인해주세요", HttpStatus.BAD_REQUEST.value()),

    // 상품 관련
    PRODUCT_NAME_REQUIRED("PRODUCT_NAME_REQUIRED", "상품명은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_NAME_INVALID_LENGTH("PRODUCT_NAME_INVALID_LENGTH", "상품명은 1-100자 사이여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_NAME_INVALID_FORMAT("PRODUCT_NAME_INVALID_FORMAT", "상품명에 허용되지 않는 문자가 포함되어 있습니다.",
            HttpStatus.BAD_REQUEST.value()),
    PRODUCT_TEXT_REQUIRED("PRODUCT_TEXT_REQUIRED", "상품 설명은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_TEXT_INVALID_LENGTH("PRODUCT_TEXT_INVALID_LENGTH", "상품 설명은 1-255자 사이여야 합니다.",
            HttpStatus.BAD_REQUEST.value()),
    PRODUCT_PROFANITY_DETECTED("PRODUCT_PROFANITY_DETECTED", "상품명 또는 설명에 부적절한 내용이 포함되어 있습니다.",
            HttpStatus.BAD_REQUEST.value()),
    PRODUCT_TYPE_REQUIRED("PRODUCT_TYPE_REQUIRED", "상품 타입은 필수 선택입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_TYPE_INVALID("PRODUCT_TYPE_INVALID", "유효하지 않은 상품 타입입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_CATEGORY_REQUIRED("PRODUCT_CATEGORY_REQUIRED", "상품 카테고리는 필수 선택입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_CATEGORY_INVALID("PRODUCT_CATEGORY_INVALID", "유효하지 않은 상품 카테고리입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_PRICE_REQUIRED("PRODUCT_PRICE_REQUIRED", "상품 가격은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_PRICE_TOO_LOW("PRODUCT_PRICE_TOO_LOW", "상품 가격은 100원 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_PRICE_INVALID_UNIT("PRODUCT_PRICE_INVALID_UNIT", "상품 가격은 10원 단위여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_IMAGES_REQUIRED("PRODUCT_IMAGES_REQUIRED", "상품 이미지를 업로드해주세요.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_IMAGES_TOO_MANY("PRODUCT_IMAGES_TOO_MANY", "상품 이미지는 최대 3개까지 업로드 가능합니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_IMAGE_URL_INVALID("PRODUCT_IMAGE_URL_INVALID", "유효하지 않은 이미지 URL입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_IMAGE_FORMAT_INVALID("PRODUCT_IMAGE_FORMAT_INVALID", "지원하지 않는 이미지 형식입니다. (jpg, jpeg, png, gif만 지원)",
            HttpStatus.BAD_REQUEST.value()),
    PRODUCT_AD_TIER_INVALID("PRODUCT_AD_TIER_INVALID", "유효하지 않은 광고 티어입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_INSUFFICIENT_SSAL("PRODUCT_INSUFFICIENT_SSAL", "쌀이 부족하여 광고 티어를 설정할 수 없습니다.",
            HttpStatus.BAD_REQUEST.value()),
    PRODUCT_NOT_FOUND("PRODUCT_NOT_FOUND", "요청한 상품을 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),
    PRODUCT_ACCESS_DENIED("PRODUCT_ACCESS_DENIED", "해당 상품에 대한 권한이 없습니다.", HttpStatus.FORBIDDEN.value()),
    PRODUCT_CANNOT_MODIFY("PRODUCT_CANNOT_MODIFY", "판매된 상품은 수정할 수 없습니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_CANNOT_DELETE("PRODUCT_CANNOT_DELETE", "예치금이 있는 상품은 삭제할 수 없습니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_INVALID_LIMIT("PRODUCT_INVALID_LIMIT", "유효하지 않은 limit 값입니다. (1-20)", HttpStatus.BAD_REQUEST.value()),
    MANITO_TODATE_REQUIRED("MANITO_TODATE_REQUIRED", "마니또 종료일은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    MANITO_TODATE_IN_PAST("MANITO_TODATE_IN_PAST", "마니또 종료일은 과거 날짜로 설정할 수 없습니다.", HttpStatus.BAD_REQUEST.value()),
    MANITO_PERIOD_EXCEEDED("MANITO_PERIOD_EXCEEDED", "마니또 기간은 최대 7일까지 설정 가능합니다.", HttpStatus.BAD_REQUEST.value()),
    MANITO_ALREADY_ENDED("MANITO_ALREADY_ENDED", "이미 종료된 마니또는 수정할 수 없습니다.", HttpStatus.BAD_REQUEST.value()),
    SEARCH_KEYWORD_REQUIRED("SEARCH_KEYWORD_REQUIRED", "검색 키워드는 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    SEARCH_KEYWORD_INVALID_LENGTH("SEARCH_KEYWORD_INVALID_LENGTH", "검색 키워드는 1-50자 사이여야 합니다.",
            HttpStatus.BAD_REQUEST.value()),
    PAGE_TOO_SMALL("PAGE_TOO_SMALL", "페이지 번호는 1 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    SIZE_TOO_SMALL("SIZE_TOO_SMALL", "페이지 크기는 최소 1개 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    SIZE_TOO_LARGE("SIZE_TOO_LARGE", "페이지 크기는 최대 10개까지 가능합니다.", HttpStatus.BAD_REQUEST.value()),
    SORT_BY_INVALID("SORT_BY_INVALID", "유효하지 않은 정렬 기준입니다.", HttpStatus.BAD_REQUEST.value()),
    ORDER_INVALID("ORDER_INVALID", "유효하지 않은 정렬 순서입니다.", HttpStatus.BAD_REQUEST.value()),
    PRICE_MIN_INVALID("PRICE_MIN_INVALID", "최소 가격은 0원 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    PRICE_MAX_INVALID("PRICE_MAX_INVALID", "최대 가격은 0원 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),

    // 예치금 관련
    DEPOSIT_NOT_FOUND("DEPOSIT_NOT_FOUND", "요청한 예치금을 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),
    DEPOSIT_ALREADY_EXISTS("DEPOSIT_ALREADY_EXISTS", "이미 해당 상품에 예치금을 등록하셨습니다.", HttpStatus.BAD_REQUEST.value()),
    DEPOSIT_ACCESS_DENIED("DEPOSIT_ACCESS_DENIED", "해당 예치금에 대한 권한이 없습니다.", HttpStatus.FORBIDDEN.value()),
    DEPOSIT_ALREADY_PROCESSED("DEPOSIT_ALREADY_PROCESSED", "이미 처리된 예치금입니다.", HttpStatus.CONFLICT.value()),
    DEPOSIT_PRICE_REQUIRED("DEPOSIT_PRICE_REQUIRED", "예치금은 필수 입력입니다.", HttpStatus.BAD_REQUEST.value()),
    DEPOSIT_PRICE_TOO_LOW("DEPOSIT_PRICE_TOO_LOW", "예치금은 100원 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    DEPOSIT_PRICE_INVALID_UNIT("DEPOSIT_PRICE_INVALID_UNIT", "예치금은 10원 단위여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    DEPOSIT_SELF_PRODUCT_NOT_ALLOWED("DEPOSIT_SELF_PRODUCT_NOT_ALLOWED", "본인이 등록한 상품에는 예치금을 등록할 수 없습니다.",
            HttpStatus.BAD_REQUEST.value()),
    PRODUCT_ALREADY_SOLD("PRODUCT_ALREADY_SOLD", "이미 판매된 상품입니다.", HttpStatus.BAD_REQUEST.value()),
    PRODUCT_NOT_ACTIVE("PRODUCT_NOT_ACTIVE", "비활성 상품입니다.", HttpStatus.GONE.value()),
    INSUFFICIENT_SSAL("INSUFFICIENT_SSAL", "쌀이 부족합니다.", HttpStatus.BAD_REQUEST.value()),
    USER_BLOCKED("USER_BLOCKED", "정지된 사용자입니다.", HttpStatus.FORBIDDEN.value()),
    FINAL_PRICE_TOO_LOW("FINAL_PRICE_TOO_LOW", "최종 가격은 100원 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    FINAL_PRICE_INVALID_UNIT("FINAL_PRICE_INVALID_UNIT", "최종 가격은 10원 단위여야 합니다.", HttpStatus.BAD_REQUEST.value()),

    INVALID_DATE_RANGE("INVALID_DATE_RANGE", "시작 일시는 종료 일시보다 이전이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_DATE_FORMAT("INVALID_DATE_FORMAT", "올바르지 않은 날짜 형식입니다. (ISO 8601 with timezone)",
            HttpStatus.BAD_REQUEST.value()),
    INVALID_PERIOD_FORMAT("INVALID_PERIOD_FORMAT", "올바르지 않은 조회 기간입니다. (day, week, month, year)",
            HttpStatus.BAD_REQUEST.value()),
    INVALID_TRADE_PRICE("INVALID_TRADE_PRICE", "거래 금액은 0이 될 수 없습니다.", HttpStatus.BAD_REQUEST.value()),

    // 거래 API 관련
    TRADE_SAME_USER("TRADE_SAME_USER", "구매자와 판매자는 같을 수 없습니다.", HttpStatus.BAD_REQUEST.value()),
    TRADE_NOT_FOUND("TRADE_NOT_FOUND", "요청한 거래를 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),
    TRADE_ACCESS_DENIED("TRADE_ACCESS_DENIED", "해당 거래에 대한 권한이 없습니다.", HttpStatus.FORBIDDEN.value()),
    INVALID_PERIOD("INVALID_PERIOD", "유효하지 않은 조회 기간입니다. (DAILY, WEEKLY, MONTHLY, ALL)", HttpStatus.BAD_REQUEST.value()),
    INVALID_TRADE_TYPE("INVALID_TRADE_TYPE", "유효하지 않은 거래 타입입니다. (MANITO, ITEM, ALL)", HttpStatus.BAD_REQUEST.value()),
    INVALID_TRADE_CATEGORY("INVALID_TRADE_CATEGORY",
            "유효하지 않은 상품 카테고리입니다. (STATIONERY, CLOTHING, HOBBIES, BEAUTY, BOOKS, OTHERS, ALL)",
            HttpStatus.BAD_REQUEST.value()),

    // 댓글 관련
    COMMENT_NOT_FOUND("COMMENT_NOT_FOUND", "댓글을 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),
    PRODUCT_NOT_FOUND_FOR_COMMENT("PRODUCT_NOT_FOUND_FOR_COMMENT", "댓글 작성 가능한 상품을 찾을 수 없습니다.",
            HttpStatus.NOT_FOUND.value()),
    COMMENT_CONTENT_REQUIRED("COMMENT_CONTENT_REQUIRED", "댓글 내용은 필수입니다.", HttpStatus.BAD_REQUEST.value()),
    COMMENT_CONTENT_TOO_LONG("COMMENT_CONTENT_TOO_LONG", "댓글 내용은 255자 이하여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    COMMENT_CONTENT_TOO_SHORT("COMMENT_CONTENT_TOO_SHORT", "댓글 내용은 1자 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    COMMENT_PROFANITY_DETECTED("COMMENT_PROFANITY_DETECTED", "댓글에 부적절한 내용이 포함되어 있습니다.", HttpStatus.BAD_REQUEST.value()),
    COMMENT_HTML_TAGS_DETECTED("COMMENT_HTML_TAGS_DETECTED", "댓글에 HTML 태그가 포함되어 있습니다.", HttpStatus.BAD_REQUEST.value()),
    COMMENT_DEPTH_LIMIT_EXCEEDED("COMMENT_DEPTH_LIMIT_EXCEEDED", "댓글 답글 깊이 제한을 초과했습니다.",
            HttpStatus.BAD_REQUEST.value()),
    COMMENT_GROUP_ORDER_LIMIT_EXCEEDED("COMMENT_GROUP_ORDER_LIMIT_EXCEEDED", "댓글 그룹 순서 제한을 초과했습니다.",
            HttpStatus.BAD_REQUEST.value()),
    COMMENT_SPAM_DETECTED("COMMENT_SPAM_DETECTED", "연속 댓글 작성 제한을 초과했습니다.", HttpStatus.TOO_MANY_REQUESTS.value()),
    COMMENT_SCHOOL_MISMATCH("COMMENT_SCHOOL_MISMATCH", "다른 학교 상품에는 댓글을 작성할 수 없습니다.", HttpStatus.FORBIDDEN.value()),
    COMMENT_PRODUCT_MISMATCH("COMMENT_PRODUCT_MISMATCH", "부모 댓글이 다른 상품에 속해 있습니다.", HttpStatus.BAD_REQUEST.value()),
    COMMENT_NOT_MODIFIABLE("COMMENT_NOT_MODIFIABLE", "해당 상품에는 댓글을 작성할 수 없습니다.", HttpStatus.BAD_REQUEST.value()),

    // 카테고리 관련 (공통)
    CATEGORY_INVALID("CATEGORY_INVALID", "유효하지 않은 카테고리입니다.", HttpStatus.BAD_REQUEST.value()),
    
    // 뉴스 관련
    NEWS_NOT_FOUND("NEWS_NOT_FOUND", "뉴스가 존재하지 않습니다.", HttpStatus.NOT_FOUND.value()),
    START_DATE_REQUIRED("START_DATE_REQUIRED", "startDate는 필수입니다.", HttpStatus.BAD_REQUEST.value()),
    END_DATE_REQUIRED("END_DATE_REQUIRED", "endDate는 필수입니다.", HttpStatus.BAD_REQUEST.value()),
    DATE_RANGE_TOO_WIDE("DATE_RANGE_TOO_WIDE", "조회 기간은 최대 31일까지 가능합니다.", HttpStatus.BAD_REQUEST.value()),
    // 광고 관련
    ADVERTISEMENT_TYPE_INVALID("ADVERTISEMENT_TYPE_INVALID", "유효하지 않은 상품 타입입니다. ITEM 또는 MANITO만 허용됩니다.",
            HttpStatus.BAD_REQUEST.value()),
    ADVERTISEMENT_UPDATE_COOLDOWN("ADVERTISEMENT_UPDATE_COOLDOWN", "광고를 수정한 지 7일이 지나지 않았습니다.", HttpStatus.BAD_REQUEST.value()),

    // CommentValidator에서 사용하는 페이징 관련 ErrorCode 상수들 - 누락되어 컴파일 에러 발생하여 추가
    INVALID_OFFSET("INVALID_OFFSET", "오프셋 값이 유효하지 않습니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_LIMIT_MIN("INVALID_LIMIT_MIN", "리미트 값은 1 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_LIMIT_MAX("INVALID_LIMIT_MAX", "리미트 값은 100 이하여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_PAGE("INVALID_PAGE", "페이지 번호는 1 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_SIZE_MIN("INVALID_SIZE_MIN", "페이지 크기는 1 이상이어야 합니다.", HttpStatus.BAD_REQUEST.value()),
    INVALID_SIZE_MAX("INVALID_SIZE_MAX", "페이지 크기는 100 이하여야 합니다.", HttpStatus.BAD_REQUEST.value()),

    // 알림 관련
    NOTIFICATION_NOT_FOUND("NOTIFICATION_NOT_FOUND", "알림을 찾을 수 없습니다.", HttpStatus.NOT_FOUND.value()),
    NOTIFICATION_ACCESS_DENIED("NOTIFICATION_ACCESS_DENIED", "해당 알림에 대한 권한이 없습니다.", HttpStatus.FORBIDDEN.value()),
    NOTIFICATION_ALREADY_READ("NOTIFICATION_ALREADY_READ", "이미 읽은 알림입니다.", HttpStatus.BAD_REQUEST.value()),
    NOTIFICATION_TITLE_REQUIRED("NOTIFICATION_TITLE_REQUIRED", "알림 제목은 필수입니다.", HttpStatus.BAD_REQUEST.value()),
    NOTIFICATION_TITLE_TOO_LONG("NOTIFICATION_TITLE_TOO_LONG", "알림 제목은 50자 이하여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    NOTIFICATION_URL_TOO_LONG("NOTIFICATION_URL_TOO_LONG", "알림 URL은 255자 이하여야 합니다.", HttpStatus.BAD_REQUEST.value()),
    NOTIFICATION_TYPE_REQUIRED("NOTIFICATION_TYPE_REQUIRED", "알림 타입은 필수입니다.", HttpStatus.BAD_REQUEST.value()),
    NOTIFICATION_PUBLISHER_REQUIRED("NOTIFICATION_PUBLISHER_REQUIRED", "알림 발행자는 필수입니다.",
            HttpStatus.BAD_REQUEST.value()),
    NOTIFICATION_SUBSCRIBER_REQUIRED("NOTIFICATION_SUBSCRIBER_REQUIRED", "알림 수신자는 필수입니다.",
            HttpStatus.BAD_REQUEST.value()),
    NOTIFICATION_SELF_NOT_ALLOWED("NOTIFICATION_SELF_NOT_ALLOWED", "자신에게는 알림을 생성할 수 없습니다.",
            HttpStatus.BAD_REQUEST.value()),

    // 외부 서비스 통신 관련
    EXTERNAL_SERVICE_ERROR("EXTERNAL_SERVICE_ERROR", "외부 서비스 연동 중 오류가 발생했습니다.",
            HttpStatus.INTERNAL_SERVER_ERROR.value());

    private final String code;
    private final String message;
    private final int status;

    /**
     * 주어진 이름으로 ErrorCode를 조회하며, 존재하지 않으면 Optional.empty()를 반환한다.
     */
    public static Optional<ErrorCode> safeValueOf(final String name) {
        try {
            return Optional.of(ErrorCode.valueOf(name));
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
