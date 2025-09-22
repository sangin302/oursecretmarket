package com.a306.osm.domain.deposit.validator;

import static com.a306.osm.global.constants.ErrorCode.DEPOSIT_SELF_PRODUCT_NOT_ALLOWED;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.BDDMockito.given;

import com.a306.osm.domain.deposit.repository.DepositRepository;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.global.constants.ProductCategory;
import com.a306.osm.global.constants.TradeType;
import com.a306.osm.global.exception.BusinessException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class DepositValidatorTest {

    @InjectMocks
    private DepositValidator depositValidator;

    @Mock
    private DepositRepository depositRepository;

    @Test
    @DisplayName("본인 상품 검증 - 본인 상품인 경우 예외 발생")
    void validateNotSelfProduct_본인상품인경우_예외발생() {
        // given
        final Integer userId = 123;
        final User user = createTestUser(userId);
        final Product product = createTestProduct(user);

        // when & then
        assertThatThrownBy(() -> depositValidator.validateNotSelfProduct(product, userId))
                .isInstanceOf(BusinessException.class)
                .hasFieldOrPropertyWithValue("errorCode", DEPOSIT_SELF_PRODUCT_NOT_ALLOWED);
    }

    @Test
    @DisplayName("본인 상품 검증 - 다른 사용자 상품인 경우 정상 처리")
    void validateNotSelfProduct_다른사용자상품인경우_정상처리() {
        // given
        final Integer productOwnerId = 123;
        final Integer buyerId = 456; // 다른 사용자
        final User productOwner = createTestUser(productOwnerId);
        final Product product = createTestProduct(productOwner);

        // when & then
        assertDoesNotThrow(() -> depositValidator.validateNotSelfProduct(product, buyerId));
    }

    private User createTestUser(final Integer userId) {
        final School school = School.builder()
                .name("테스트학교")
                .build();
        ReflectionTestUtils.setField(school, "id", 1);

        final User user = User.builder()
                .email("test" + userId + "@example.com")
                .password("password123")
                .name("테스트유저" + userId)
                .nickname("테스트닉네임" + userId)
                .grade(3)
                .className("1반")
                .provider(Provider.LOCAL)
                .providerId(UUID.randomUUID().toString())
                .school(school)
                .ssal(10000)
                .build();
        ReflectionTestUtils.setField(user, "id", userId);
        return user;
    }

    private Product createTestProduct(final User user) {
        final Product product = Product.builder()
                .name("테스트 상품")
                .text("테스트 상품 설명")
                .imageUrls(List.of("http://example.com/image.jpg"))
                .type(TradeType.ITEM)
                .category(ProductCategory.OTHERS)
                .price(10000)
                .user(user)
                .build();
        ReflectionTestUtils.setField(product, "id", 1);
        ReflectionTestUtils.setField(product, "createdAt", LocalDateTime.now());
        ReflectionTestUtils.setField(product, "updatedAt", LocalDateTime.now());
        return product;
    }
}