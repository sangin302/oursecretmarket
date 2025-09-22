package com.a306.osm.domain.news.validator;

import com.a306.osm.domain.news.dto.request.NewsListRequest;
import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.exception.BusinessException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ExtendWith(MockitoExtension.class)
@DisplayName("NewsValidator 단위 테스트")
class NewsValidatorTest {

    @InjectMocks
    private NewsValidator newsValidator;

    @Test
    @DisplayName("뉴스 목록 조회 요청 검증 성공 - 모든 파라미터 유효")
    void validateNewsListRequest_성공_모든_파라미터_유효() {
        // given
        NewsListRequest request = new NewsListRequest("ECONOMIES", 1, 6);

        // when & then
        assertThatCode(() -> newsValidator.validateNewsListRequest(request))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("뉴스 목록 조회 요청 검증 성공 - 카테고리만 null")
    void validateNewsListRequest_성공_카테고리_null() {
        // given
        NewsListRequest request = new NewsListRequest(null, 1, 6);

        // when & then
        assertThatCode(() -> newsValidator.validateNewsListRequest(request))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("카테고리 유효성 검증 성공 - 유효한 카테고리들")
    @ValueSource(strings = {"SECURITIES", "REAL_ESTATES", "ECONOMIES"})
    void validateCategory_성공_유효한_카테고리(String category) {
        // when & then
        assertThatCode(() -> newsValidator.validateCategory(category))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("카테고리 유효성 검증 성공 - null과 빈 문자열")
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "\t", "\n"})
    void validateCategory_성공_null과_빈_문자열(String category) {
        // when & then
        assertThatCode(() -> newsValidator.validateCategory(category))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("카테고리 유효성 검증 실패 - 유효하지 않은 카테고리들")
    @ValueSource(strings = {"INVALID", "securities", "REAL_ESTATE", "ECONOMY", "NEWS", "ALL"})
    void validateCategory_실패_유효하지_않은_카테고리(String invalidCategory) {
        // when & then
        assertThatThrownBy(() -> newsValidator.validateCategory(invalidCategory))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.CATEGORY_INVALID);
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 성공 - 유효한 값들")
    @MethodSource("유효한_페이지네이션_파라미터")
    void validatePaginationParams_성공_유효한_값들(Integer page, Integer size) {
        // when & then
        assertThatCode(() -> newsValidator.validatePaginationParams(page, size))
                .doesNotThrowAnyException();
    }

    static Stream<Arguments> 유효한_페이지네이션_파라미터() {
        return Stream.of(
                Arguments.of(1, 1),      // 최소값
                Arguments.of(1, 6),      // 기본값
                Arguments.of(1, 10),     // 최대값
                Arguments.of(100, 5),    // 큰 페이지 번호
                Arguments.of(null, null), // 모두 null
                Arguments.of(null, 6),   // page만 null
                Arguments.of(1, null)    // size만 null
        );
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 실패 - 페이지 번호가 1보다 작음")
    @ValueSource(ints = {0, -1, -10})
    void validatePaginationParams_실패_페이지_번호_너무_작음(int invalidPage) {
        // when & then
        assertThatThrownBy(() -> newsValidator.validatePaginationParams(invalidPage, 6))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.PAGE_TOO_SMALL);
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 실패 - 페이지 크기가 1보다 작음")
    @ValueSource(ints = {0, -1, -5})
    void validatePaginationParams_실패_페이지_크기_너무_작음(int invalidSize) {
        // when & then
        assertThatThrownBy(() -> newsValidator.validatePaginationParams(1, invalidSize))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.SIZE_TOO_SMALL);
    }

    @ParameterizedTest
    @DisplayName("페이지네이션 파라미터 검증 실패 - 페이지 크기가 100보다 큼")
    @ValueSource(ints = {101, 200, 1000})
    void validatePaginationParams_실패_페이지_크기_너무_큼(int invalidSize) {
        // when & then
        assertThatThrownBy(() -> newsValidator.validatePaginationParams(1, invalidSize))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.SIZE_TOO_LARGE);
    }

    @Test
    @DisplayName("개별 카테고리 검증 - null 처리 확인")
    void validateCategory_개별_테스트_null() {
        // when & then
        assertThatCode(() -> newsValidator.validateCategory(null))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("개별 페이지네이션 검증 - null 값들 처리 확인")
    void validatePaginationParams_개별_테스트_null값들() {
        // when & then
        assertThatCode(() -> newsValidator.validatePaginationParams(null, null))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @DisplayName("복합 에러 테스트 - 페이지와 크기 모두 잘못된 경우")
    @MethodSource("잘못된_페이지네이션_조합")
    void validatePaginationParams_복합_에러_테스트(Integer page, Integer size, ErrorCode expectedError) {
        // when & then
        assertThatThrownBy(() -> newsValidator.validatePaginationParams(page, size))
                .isInstanceOf(BusinessException.class)
                .extracting(ex -> ((BusinessException) ex).getErrorCode())
                .isEqualTo(expectedError);
    }

    static Stream<Arguments> 잘못된_페이지네이션_조합() {
        return Stream.of(
                // 페이지 에러가 먼저 체크됨
                Arguments.of(0, 101, ErrorCode.PAGE_TOO_SMALL),
                Arguments.of(-1, 0, ErrorCode.PAGE_TOO_SMALL),
                // 페이지가 유효하면 크기 에러 체크
                Arguments.of(1, 0, ErrorCode.SIZE_TOO_SMALL),
                Arguments.of(5, 101, ErrorCode.SIZE_TOO_LARGE)
        );
    }
}
