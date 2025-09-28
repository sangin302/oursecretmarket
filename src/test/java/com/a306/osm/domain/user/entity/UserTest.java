package com.a306.osm.domain.user.entity;

import static com.a306.osm.global.constants.ErrorCode.INSUFFICIENT_SSAL;
import static com.a306.osm.global.constants.ErrorCode.INVALID_TRADE_PRICE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.global.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserTest {

    private User user;
    private School school;

    @BeforeEach
    void setUp() {
        school = School.builder().name("테스트 대학교").city("서울").boolMiddle(false).build();

        user = User.builder()
                .name("테스트 사용자")
                .email("test@example.com")
                .nickname("testuser")
                .password("password123")
                .grade(3)
                .className("A반")
                .ssal(10000)
                .accumulatedSsal(50000)
                .provider(Provider.LOCAL)
                .boolBlocked(false)
                .quizStreak(5)
                .boolActive(true)
                .school(school)
                .build();
    }

    @Test
    void 쌀_차감_성공() {
        // given
        int initialSsal = user.getSsal();
        int deductAmount = 3000;

        // when
        user.deductSsal(deductAmount);

        // then
        assertThat(user.getSsal()).isEqualTo(initialSsal - deductAmount);
    }

    @Test
    void 쌀_차감시_잔액_부족하면_예외발생() {
        // given
        int deductAmount = user.getSsal() + 1000;

        // when & then
        assertThatThrownBy(() -> user.deductSsal(deductAmount))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INSUFFICIENT_SSAL);
    }

    @Test
    void 쌀_차감시_음수_금액이면_예외발생() {
        // given
        int invalidAmount = -1000;

        // when & then
        assertThatThrownBy(() -> user.deductSsal(invalidAmount))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_TRADE_PRICE);
    }

    @Test
    void 쌀_차감시_0원이면_예외발생() {
        // given
        int invalidAmount = 0;

        // when & then
        assertThatThrownBy(() -> user.deductSsal(invalidAmount))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_TRADE_PRICE);
    }

    @Test
    void 쌀_추가_성공() {
        // given
        int initialSsal = user.getSsal();
        int addAmount = 5000;

        // when
        user.addSsal(addAmount);

        // then
        assertThat(user.getSsal()).isEqualTo(initialSsal + addAmount);
    }

    @Test
    void 쌀_추가시_음수_금액이면_예외발생() {
        // given
        int invalidAmount = -5000;

        // when & then
        assertThatThrownBy(() -> user.addSsal(invalidAmount))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_TRADE_PRICE);
    }

    @Test
    void 쌀_추가시_0원이면_예외발생() {
        // given
        int invalidAmount = 0;

        // when & then
        assertThatThrownBy(() -> user.addSsal(invalidAmount))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", INVALID_TRADE_PRICE);
    }

    @Test
    void 누적쌀_업데이트_성공() {
        // given
        int initialAccumulated = user.getAccumulatedSsal();
        int addAmount = 3000;

        // when
        user.updateAccumulatedSsal(addAmount);

        // then
        assertThat(user.getAccumulatedSsal()).isEqualTo(initialAccumulated + addAmount);
    }

    @Test
    void 누적쌀_업데이트시_음수면_변경안됨() {
        // given
        int initialAccumulated = user.getAccumulatedSsal();
        int negativeAmount = -1000;

        // when
        user.updateAccumulatedSsal(negativeAmount);

        // then
        assertThat(user.getAccumulatedSsal()).isEqualTo(initialAccumulated);
    }

    @Test
    void 누적쌀_업데이트시_0이면_변경안됨() {
        // given
        int initialAccumulated = user.getAccumulatedSsal();

        // when
        user.updateAccumulatedSsal(0);

        // then
        assertThat(user.getAccumulatedSsal()).isEqualTo(initialAccumulated);
    }

    @Test
    void 쌀_잔액_충분함_확인() {
        // given
        int checkAmount = user.getSsal() - 1000;

        // when
        boolean result = user.hasSufficientSsal(checkAmount);

        // then
        assertThat(result).isTrue();
    }

    @Test
    void 쌀_잔액_부족함_확인() {
        // given
        int checkAmount = user.getSsal() + 1000;

        // when
        boolean result = user.hasSufficientSsal(checkAmount);

        // then
        assertThat(result).isFalse();
    }

    @Test
    void 쌀_잔액_정확히_같음_확인() {
        // given
        int checkAmount = user.getSsal();

        // when
        boolean result = user.hasSufficientSsal(checkAmount);

        // then
        assertThat(result).isTrue();
    }

    @Test
    void 퀴즈_연속_횟수_업데이트_어제_기록_있음() {
        // given
        int initialStreak = user.getQuizStreak();
        boolean hasYesterdayRecord = true;

        // when
        user.updateQuizStreak(hasYesterdayRecord);

        // then
        assertThat(user.getQuizStreak()).isEqualTo(initialStreak + 1);
    }

    @Test
    void 퀴즈_연속_횟수_업데이트_어제_기록_없음() {
        // given
        boolean hasYesterdayRecord = false;

        // when
        user.updateQuizStreak(hasYesterdayRecord);

        // then
        assertThat(user.getQuizStreak()).isEqualTo(1); // 새로운 연속 시작
    }
}
