package com.a306.osm.domain.news.validator;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.domain.news.entity.NewsCategory;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

// @formatter:off
/**
 * News 도메인의 비즈니스 유효성 검증을 담당하는 클래스 왜 Validator가 필요한가요?
 * 1. @Valid 어노테이션으로는 복잡한 비즈니스 로직 검증 불가
 * 2. 여러 필드 간의 조건부 검증 (예: A가있으면 B는 필수)
 * 3. 데이터베이스 조회가 필요한 검증 (예: 중복 확인)
 * 4. 비즈니스 규칙 변경시 한 곳에서 관리 가능 어노테이션 설명:
 *
 * @Component: Spring IoC 컨테이너에 빈으로 등록
 * @RequiredArgsConstructor: final 필드에 대한 생성자 자동 생성 (Lombok)
 * @Slf4j: 로깅을 위한 Logger 자동 생성 (Lombok)
 */
// @formatter:on
@Component
@RequiredArgsConstructor
@Slf4j
public class NewsValidator {

    // 로그 메시지에 사용할 접두사 (일관된 로깅을 위해)
    private static final String LOG_PREFIX = "[NewsValidator] ";

    /**
     * 뉴스 목록 조회 요청의 유효성을 검증합니다.
     *
     * @param request 검증할 뉴스 목록 요청 객체
     * @throws BusinessException 유효성 검증 실패시 발생
     */
    public void validateNewsListRequest(final NewsListRequest request) {
        log.debug("{} 뉴스 목록 요청 유효성 검증 시작: page={}, size={}, startDate={}, endDate={}",
                LOG_PREFIX, request.page(), request.size(), request.startDate(), request.endDate());

        // 각각의 검증 메서드 호출
        validatePaginationParams(request.page(), request.size());
        validateDateRange(request.startDate(), request.endDate());

        log.debug("{} 뉴스 목록 요청 유효성 검증 완료", LOG_PREFIX);
    }

    /**
     * 뉴스 카테고리 유효성을 검증합니다.
     *
     * @param category 검증할 카테고리 (null 허용 - 전체 조회)
     */
    public void validateCategory(final String category) {
        if (!StringUtils.hasText(category)) {
            log.debug("{} 카테고리가 지정되지 않음 - 전체 뉴스 조회", LOG_PREFIX);
            return;
        }

        log.debug("{} 카테고리 유효성 검증: category={}", LOG_PREFIX, category);

        try {
            NewsCategory.valueOf(category);
        } catch (IllegalArgumentException e) {
            log.warn("{} 유효하지 않은 카테고리: category={}", LOG_PREFIX, category);
            throw new BusinessException(ErrorCode.CATEGORY_INVALID);
        }

        log.debug("{} 카테고리 유효성 검증 완료: category={}", LOG_PREFIX, category);
    }

    /**
     * 페이지네이션 파라미터의 유효성을 검증합니다.
     *
     * @param page 페이지 번호 (1부터 시작)
     * @param size 페이지당 항목 수
     */
    public void validatePaginationParams(final Integer page, final Integer size) {
        log.debug("{} 페이지네이션 파라미터 검증 시작: page={}, size={}", LOG_PREFIX, page, size);

        validatePage(page);
        validateSize(size);

        log.debug("{} 페이지네이션 파라미터 검증 완료", LOG_PREFIX);
    }

    /**
     * 페이지 번호 유효성을 검증합니다.
     *
     * @param page 페이지 번호 (null 허용, 값이 있을 경우 1 이상이어야 함)
     */
    private void validatePage(final Integer page) {
        if (!Objects.isNull(page) && page < 1) {
            log.warn("{} 잘못된 페이지 번호: page={}", LOG_PREFIX, page);
            throw new BusinessException(ErrorCode.PAGE_TOO_SMALL);
        }
    }

    /**
     * 페이지 크기(size) 유효성을 검증합니다.
     *
     * @param size 페이지당 항목 수 (null 허용, 값이 있을 경우 1~10 범위)
     */
    private void validateSize(final Integer size) {
        if (Objects.isNull(size)) {
            return;
        }

        if (size < 1) {
            log.warn("{} 페이지 크기가 너무 작음: size={}", LOG_PREFIX, size);
            throw new BusinessException(ErrorCode.SIZE_TOO_SMALL);
        }

        if (size > 10) {
            log.warn("{} 페이지 크기가 너무 큼: size={}", LOG_PREFIX, size);
            throw new BusinessException(ErrorCode.SIZE_TOO_LARGE);
        }
    }

    /**
     * 날짜 범위의 유효성을 검증합니다.
     *
     * @param startDate 시작 날짜
     * @param endDate   종료 날짜
     */
    private void validateDateRange(final LocalDate startDate, final LocalDate endDate) {
        log.debug("{} 날짜 범위 검증 시작: startDate={}, endDate={}", LOG_PREFIX, startDate, endDate);

        if (startDate == null) {
            log.warn("{} 시작 날짜가 누락됨", LOG_PREFIX);
            throw new BusinessException(ErrorCode.START_DATE_REQUIRED);
        }

        if (endDate == null) {
            log.warn("{} 종료 날짜가 누락됨", LOG_PREFIX);
            throw new BusinessException(ErrorCode.END_DATE_REQUIRED);
        }

        // endDate >= startDate 검증
        if (endDate.isBefore(startDate)) {
            log.warn("{} 종료 날짜가 시작 날짜보다 이전: startDate={}, endDate={}", 
                    LOG_PREFIX, startDate, endDate);
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE);
        }

        // 최대 31일 제한 검증
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1; // 시작일과 종료일 포함
        if (daysBetween > 31) {
            log.warn("{} 조회 기간이 31일을 초과: {}일", LOG_PREFIX, daysBetween);
            throw new BusinessException(ErrorCode.DATE_RANGE_TOO_WIDE);
        }

        log.debug("{} 날짜 범위 검증 완료: 조회 기간 {}일", LOG_PREFIX, daysBetween);
    }
}
