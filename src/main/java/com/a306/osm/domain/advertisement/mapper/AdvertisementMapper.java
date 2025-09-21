package com.a306.osm.domain.advertisement.mapper;

import com.a306.osm.domain.advertisement.dto.response.AdvertisementSummary;
import com.a306.osm.domain.advertisement.entity.Advertisement;
import com.a306.osm.domain.product.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;
import java.util.Objects;

@Mapper(
        componentModel = "spring",
        imports = {  },
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface AdvertisementMapper {

//    @Mapping(target = "productId", source = "id")
//    @Mapping(target = "name", source = "name")
//    @Mapping(target = "thumbnailImage", expression = "java(getThumbnail(product.getImageUrls()))")
//    @Mapping(target = "type", expression = "java(product.getType().getDescription())")
//    @Mapping(target = "category", expression = "java(product.getCategory().getDescription())")
//    @Mapping(target = "price", source = "price")
//    @Mapping(target = "adTierId", source = "adTierId")
//    @Mapping(target = "createdAt", source = "createdAt")
//    AdvertisementSummary toAdvertisementSummary(Product product);

    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "name", source = "product.name")
    @Mapping(target = "thumbnailImage", expression = "java(getThumbnail(advertisement.getProduct().getImageUrls()))")
    @Mapping(target = "type", expression = "java(advertisement.getProduct().getType().getDescription())")
    @Mapping(target = "category", expression = "java(advertisement.getProduct().getCategory().getDescription())")
    @Mapping(target = "price", source = "product.price")
    @Mapping(target = "adTierId", source = "adTier.id")
    @Mapping(target = "createdAt", source = "createdAt")
    AdvertisementSummary toSummary(Advertisement advertisement);

    List<AdvertisementSummary> toAdvertisementSummary(List<Advertisement> advertisements);

    // 썸네일 이미지 가져오기
    default String getThumbnail(List<String> imageUrls) {
        return Objects.nonNull(imageUrls) && !imageUrls.isEmpty() ? imageUrls.get(0) : null;
    }
}
