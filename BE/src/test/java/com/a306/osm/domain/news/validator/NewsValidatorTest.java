package com.a306.osm.domain.news.validator;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
@DisplayName("NewsValidator 단위 테스트")
class NewsValidatorTest {

    @InjectMocks
    private NewsValidator newsValidator;

    @Test
    @DisplayName("뉴스 목록 조회 요청 검증 성공 - 모든 파라미터 유효")
    void validateNewsListRequest_success() {
        NewsListRequest request = new NewsListRequest(1, 6, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        assertThatCode(() -> newsValidator.validateNewsListRequest(request)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("카테고리 유효성 검증 성공 - 유효한 카테고리들")
    @ValueSource(strings = {"SECURITIES", "REAL_ESTATES", "ECONOMIES"})
    void validateCategory_success_validCategories(String category) {
        assertThatCode(() -> newsValidator.validateCategory(category)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("카테고리 유효성 검증 성공 - null과 공백 문자열")
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "	"})
    void validateCategory_success_nullAndBlank(String category) {
        assertThatCode(() -> newsValidator.validateCategory(category)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("카테고리 유효성 검증 실패 - 유효하지 않은 카테고리들")
    @ValueSource(strings = {"INVALID", "securities", "REAL_ESTATE", "ECONOMY"})
    void validateCategory_fail_invalidCategories(String invalidCategory) {
        assertThatThrownBy(() -> newsValidator.validateCategory(invalidCategory))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_INVALID);
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 성공 - 유효한 값들")
    @MethodSource("validPaginationProvider")
    void validatePaginationParams_success(Integer page, Integer size) {
        NewsListRequest request = new NewsListRequest(page, size, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        assertThatCode(() -> newsValidator.validateNewsListRequest(request)).doesNotThrowAnyException();
    }

    static Stream<Object[]> validPaginationProvider() {
        return Stream.of(
            new Object[]{1, 1},
            new Object[]{1, 10},
            new Object[]{100, 5},
            new Object[]{null, null},
            new Object[]{1, null},
            new Object[]{null, 6}
        );
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 실패 - 페이지 번호가 1보다 작음")
    @ValueSource(ints = {0, -1, -10})
    void validatePaginationParams_fail_pageTooSmall(int invalidPage) {
        NewsListRequest request = new NewsListRequest(invalidPage, 6, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        assertThatThrownBy(() -> newsValidator.validateNewsListRequest(request))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.PAGE_TOO_SMALL);
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 실패 - 페이지 크기가 1보다 작음")
    @ValueSource(ints = {0, -1, -5})
    void validatePaginationParams_fail_sizeTooSmall(int invalidSize) {
        NewsListRequest request = new NewsListRequest(1, invalidSize, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        assertThatThrownBy(() -> newsValidator.validateNewsListRequest(request))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.SIZE_TOO_SMALL);
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 실패 - 페이지 크기가 10보다 큼")
    @ValueSource(ints = {11, 20, 100})
    void validatePaginationParams_fail_sizeTooLarge(int invalidSize) {
        NewsListRequest request = new NewsListRequest(1, invalidSize, LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        assertThatThrownBy(() -> newsValidator.validateNewsListRequest(request))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.SIZE_TOO_LARGE);
    }

    @Test
    @DisplayName("날짜 범위 검증 성공 - 유효한 날짜 범위")
    void validateDateRange_success() {
        NewsListRequest request = new NewsListRequest(1, 6, 
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 3));
        assertThatCode(() -> newsValidator.validateNewsListRequest(request)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("날짜 범위 검증 성공 - 같은 날짜")
    void validateDateRange_success_sameDate() {
        NewsListRequest request = new NewsListRequest(1, 6, 
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 9, 1));
        assertThatCode(() -> newsValidator.validateNewsListRequest(request)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("날짜 범위 검증 성공 - 31일 정확히")
    void validateDateRange_success_exactly31Days() {
        NewsListRequest request = new NewsListRequest(1, 6, 
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 10, 1)); // 31일
        assertThatCode(() -> newsValidator.validateNewsListRequest(request)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("날짜 범위 검증 실패 - 시작 날짜 null")
    void validateDateRange_fail_startDateNull() {
        NewsListRequest request = new NewsListRequest(1, 6, null, LocalDate.of(2025, 9, 3));
        assertThatThrownBy(() -> newsValidator.validateNewsListRequest(request))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.START_DATE_REQUIRED);
    }

    @Test
    @DisplayName("날짜 범위 검증 실패 - 종료 날짜 null")
    void validateDateRange_fail_endDateNull() {
        NewsListRequest request = new NewsListRequest(1, 6, LocalDate.of(2025, 9, 1), null);
        assertThatThrownBy(() -> newsValidator.validateNewsListRequest(request))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.END_DATE_REQUIRED);
    }

    @Test
    @DisplayName("날짜 범위 검증 실패 - 종료 날짜가 시작 날짜보다 이전")
    void validateDateRange_fail_endDateBeforeStartDate() {
        NewsListRequest request = new NewsListRequest(1, 6, 
                LocalDate.of(2025, 9, 3), LocalDate.of(2025, 9, 1));
        assertThatThrownBy(() -> newsValidator.validateNewsListRequest(request))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.INVALID_DATE_RANGE);
    }

    @Test
    @DisplayName("날짜 범위 검증 실패 - 31일 초과")
    void validateDateRange_fail_moreThan31Days() {
        NewsListRequest request = new NewsListRequest(1, 6, 
                LocalDate.of(2025, 9, 1), LocalDate.of(2025, 10, 2)); // 32일
        assertThatThrownBy(() -> newsValidator.validateNewsListRequest(request))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.DATE_RANGE_TOO_WIDE);
    }

    @ParameterizedTest
    @DisplayName("카테고리 검증 성공 - 유효한 카테고리")
    @ValueSource(strings = {"SECURITIES", "REAL_ESTATES", "ECONOMIES"})
    void validateCategory_success(String category) {
        assertThatCode(() -> newsValidator.validateCategory(category)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("카테고리 검증 성공 - null 카테고리 (전체 조회)")
    void validateCategory_success_null() {
        assertThatCode(() -> newsValidator.validateCategory(null)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("카테고리 검증 성공 - 빈 문자열 카테고리 (전체 조회)")
    void validateCategory_success_empty() {
        assertThatCode(() -> newsValidator.validateCategory("")).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("카테고리 검증 실패 - 유효하지 않은 카테고리")
    @ValueSource(strings = {"INVALID", "NEWS", "SPORTS", "TECH"})
    void validateCategory_fail_invalidCategory(String invalidCategory) {
        assertThatThrownBy(() -> newsValidator.validateCategory(invalidCategory))
            .isInstanceOf(BusinessException.class)
            .hasFieldOrPropertyWithValue("errorCode", ErrorCode.CATEGORY_INVALID);
    }
}