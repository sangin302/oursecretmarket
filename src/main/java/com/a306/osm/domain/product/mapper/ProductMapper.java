package com.a306.osm.domain.product.mapper;

import com.a306.osm.domain.product.dto.response.CategoryListResponse;
import com.a306.osm.domain.product.dto.response.DepositListResponse;
import com.a306.osm.domain.product.dto.response.ProductCreateResponse;
import com.a306.osm.domain.product.dto.response.ProductDetailResponse;
import com.a306.osm.domain.product.dto.response.ProductListResponse;
import com.a306.osm.domain.product.entity.Deposit;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.entity.ProductCategory;
import com.a306.osm.domain.user.entity.User;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProductMapper {

    public ProductCreateResponse toProductCreateResponse(final Product product) {
        return new ProductCreateResponse(
                product.getId(),
                product.getName(),
                product.getText(),
                product.getImageUrl(),
                product.getType().getDescription(),
                product.getCategory().getDescription(),
                product.getPrice(),
                product.getAdTierId(),
                product.getCreatedAt()
        );
    }

    public ProductDetailResponse toProductDetailResponse(final Product product, final User seller) {
        final ProductDetailResponse.SellerInfo sellerInfo = new ProductDetailResponse.SellerInfo(
                seller.getId().intValue(),
                seller.getNickname(),
                seller.getImageUrl()
        );

        return new ProductDetailResponse(
                product.getId(),
                product.getName(),
                product.getText(),
                product.getImageUrl(),
                product.getType().getDescription(),
                product.getCategory().getDescription(),
                product.getPrice(),
                product.isBoolSold(),
                product.getAdTierId(),
                sellerInfo,
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }

    public ProductListResponse toProductListResponse(final Page<Product> productPage) {
        final List<ProductListResponse.ProductSummary> productSummaries = productPage.getContent()
                .stream()
                .map(this::toProductSummary)
                .collect(Collectors.toList());

        final ProductListResponse.PaginationInfo pagination = new ProductListResponse.PaginationInfo(
                productPage.getNumber() + 1, // Page는 0-based, 응답은 1-based
                productPage.getSize(),
                productPage.getTotalElements(),
                productPage.getTotalPages(),
                productPage.hasNext(),
                productPage.hasPrevious()
        );

        return new ProductListResponse(productSummaries, pagination);
    }

    public CategoryListResponse toCategoryListResponse() {
        final List<CategoryListResponse.CategoryInfo> categories = Arrays.stream(ProductCategory.values())
                .map(category -> new CategoryListResponse.CategoryInfo(
                        category.name(),
                        category.getDescription()
                ))
                .collect(Collectors.toList());

        return new CategoryListResponse(categories);
    }

    public DepositListResponse toDepositListResponse(final Page<Deposit> depositPage, final int totalAmount) {
        final List<DepositListResponse.DepositInfo> depositInfos = depositPage.getContent()
                .stream()
                .map(deposit -> new DepositListResponse.DepositInfo(
                        deposit.getId(),
                        deposit.getUserId(),
                        "예치자" + deposit.getUserId(), // 실제로는 User 조회 필요
                        deposit.getAmount(),
                        deposit.getCreatedAt()
                ))
                .collect(Collectors.toList());

        final ProductListResponse.PaginationInfo pagination = new ProductListResponse.PaginationInfo(
                depositPage.getNumber() + 1, // Page는 0-based, 응답은 1-based
                depositPage.getSize(),
                depositPage.getTotalElements(),
                depositPage.getTotalPages(),
                depositPage.hasNext(),
                depositPage.hasPrevious()
        );

        return new DepositListResponse(depositInfos, totalAmount, pagination);
    }

    private ProductListResponse.ProductSummary toProductSummary(final Product product) {
        final String thumbnailImage = product.getImageUrl() != null && !product.getImageUrl().isEmpty() 
                ? product.getImageUrl().get(0) : null;

        return new ProductListResponse.ProductSummary(
                product.getId(),
                product.getName(),
                thumbnailImage,
                product.getType().getDescription(),
                product.getCategory().getDescription(),
                product.getPrice(),
                product.isBoolSold(),
                product.getAdTierId(),
                product.getCreatedAt()
        );
    }
}