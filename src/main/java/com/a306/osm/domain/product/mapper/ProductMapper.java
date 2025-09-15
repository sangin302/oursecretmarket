package com.a306.osm.domain.product.mapper;

import com.a306.osm.domain.product.dto.response.CategoryListResponse;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.deposit.dto.response.DepositListResponse;
import com.a306.osm.domain.deposit.entity.Deposit;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.user.entity.User;
import com.a306.osm.domain.user.repository.UserRepository;
import com.a306.osm.global.utils.ImageUtils;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

/**
 * Product 도메인의 Entity와 DTO 간 변환을 담당하는 MapStruct 매퍼
 *
 * @Mapping 어노테이션 사용 정책:
 * - 단순 Entity ↔ DTO 변환: @Mapping으로 명시적 매핑
 * - 복잡한 로직 (enum 배열, 조건부 변환): default method 사용
 * - 헬퍼 메소드: private default method 사용
 */
@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {UserRepository.class}
)
public interface ProductMapper {

    @Mapping(target = "type", expression = "java(product.getType().getDescription())")
    @Mapping(target = "category", expression = "java(product.getCategory().getDescription())")
    @Mapping(target = "productId", source = "id")
    @Mapping(target = "images", expression = "java(convertImageUrlToArray(product.getImageUrl()))")
    ProductCreateResponse toProductCreateResponse(Product product);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "name", source = "product.name")
    @Mapping(target = "text", source = "product.text")
    @Mapping(target = "images", expression = "java(convertImageUrlToArray(product.getImageUrl()))")
    @Mapping(target = "type", expression = "java(product.getType().getDescription())")
    @Mapping(target = "category", expression = "java(product.getCategory().getDescription())")
    @Mapping(target = "price", source = "product.price")
    @Mapping(target = "boolSold", source = "product.boolSold")
    @Mapping(target = "adTierId", source = "product.adTierId")
    @Mapping(target = "seller", expression = "java(mapSellerInfo(seller))")
    @Mapping(target = "createdAt", source = "product.createdAt")
    @Mapping(target = "updatedAt", source = "product.updatedAt")
    ProductDetailResponse toProductDetailResponse(Product product, User seller);


    default ProductDetailResponse.SellerInfo mapSellerInfo(User seller) {
        return new ProductDetailResponse.SellerInfo(
                seller.getId().intValue(),
                seller.getNickname(),
                seller.getImageUrl()
        );
    }

    @Mapping(target = "products", expression = "java(mapProductSummaries(productPage.getContent()))")
    @Mapping(target = "pagination", expression = "java(mapProductPaginationInfo(productPage))")
    ProductListResponse toProductListResponse(Page<Product> productPage);

    // setter 못쓰는 record를 위한 expression에서의 헬퍼메서드
    default List<ProductListResponse.ProductSummary> mapProductSummaries(List<Product> products) {
        return products.stream()
                .map(this::toProductSummary)
                .collect(Collectors.toList());
    }

    // setter 못쓰는 record를 위한 expression에서의 헬퍼메서드
    default ProductListResponse.PaginationInfo mapProductPaginationInfo(Page<Product> productPage) {
        return new ProductListResponse.PaginationInfo(
                productPage.getNumber() + 1, // Page는 0-based, 응답은 1-based
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.hasNext(),
                productPage.hasPrevious()
        );
    }

    default CategoryListResponse toCategoryListResponse() {
        final List<CategoryListResponse.CategoryInfo> categories = Arrays.stream(ProductCategory.values())
                .map(category -> new CategoryListResponse.CategoryInfo(
                        category.name(),
                        category.getDescription()
                ))
                .collect(Collectors.toList());

        return new CategoryListResponse(categories);
    }


    @Mapping(target = "productId", source = "id")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "thumbnailImage", expression = "java(getThumbnailImage(product.getImageUrl()))")
    @Mapping(target = "type", expression = "java(product.getType().getDescription())")
    @Mapping(target = "category", expression = "java(product.getCategory().getDescription())")
    @Mapping(target = "price", source = "price")
    @Mapping(target = "boolSold", source = "boolSold")
    @Mapping(target = "adTierId", source = "adTierId")
    @Mapping(target = "createdAt", source = "createdAt")
    ProductListResponse.ProductSummary toProductSummary(Product product);

    @Mapping(target = "deposits", expression = "java(mapDepositInfos(depositPage.getContent(), userRepository))")
    @Mapping(target = "totalAmount", source = "totalAmount")
    @Mapping(target = "pagination", expression = "java(mapPaginationInfo(depositPage))")
    DepositListResponse toDepositListResponse(Page<Deposit> depositPage, int totalAmount, UserRepository userRepository);

    // setter 못쓰는 record를 위한 expression에서의 헬퍼메서드
    default String getThumbnailImage(String imageUrl) {
        final List<String> imageList = ImageUtils.stringToImageList(imageUrl);
        return imageList.isEmpty() ? null : imageList.get(0);
    }

    // setter 못쓰는 record를 위한 expression에서의 헬퍼메서드
    default List<DepositListResponse.DepositInfo> mapDepositInfos(List<Deposit> deposits, UserRepository userRepository) {
        return deposits.stream()
                .map(deposit -> {
                    final User user = userRepository.findById((long) deposit.getUserId()).orElse(null);
                    final String nickname = user != null ? user.getNickname() : "알 수 없음";

                    return new DepositListResponse.DepositInfo(
                            deposit.getId(),
                            deposit.getUserId(),
                            nickname,
                            deposit.getPrice(),
                            deposit.getCreatedAt()
                    );
                })
                .collect(Collectors.toList());
    }

    // setter 못쓰는 record를 위한 expression에서의 헬퍼메서드
    default ProductListResponse.PaginationInfo mapPaginationInfo(Page<Deposit> depositPage) {
        return new ProductListResponse.PaginationInfo(
                depositPage.getNumber() + 1, // Page는 0-based, 응답은 1-based
                depositPage.getSize(),
                depositPage.getTotalElements(),
                depositPage.getTotalPages(),
                depositPage.hasNext(),
                depositPage.hasPrevious()
        );
    }

    // 쉼표로 구분된 이미지 URL 문자열을 배열로 변환하는 헬퍼 메서드
    default String[] convertImageUrlToArray(String imageUrl) {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return new String[0];
        }
        final List<String> imageList = ImageUtils.stringToImageList(imageUrl);
        return imageList.toArray(new String[0]);
    }
}
