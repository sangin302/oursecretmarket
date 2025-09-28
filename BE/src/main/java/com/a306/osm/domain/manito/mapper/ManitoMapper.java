package com.a306.osm.domain.manito.mapper;

import com.a306.osm.domain.manito.dto.request.ManitoCreateRequest;
import com.a306.osm.domain.manito.dto.response.ManitoCreateResponse;
import com.a306.osm.domain.product.entity.Product;
import com.a306.osm.domain.product.repository.ProductRepository;
import com.a306.osm.domain.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {ProductRepository.class}
)
public interface ManitoMapper {

    @Mapping(target = "type", expression = "java(com.a306.osm.global.constants.TradeType.MANITO)")
    @Mapping(target = "fromDate", source = "request.fromDate")
    @Mapping(target = "toDate", source = "request.toDate")
    @Mapping(target = "user", source = "user")
    @Mapping(target = "category", expression = "java(com.a306.osm.global.constants.ProductCategory.OTHERS)")
    @Mapping(target = "name", source = "request.name")
    @Mapping(target = "imageUrls", source = "request.images")
    Product toManito(ManitoCreateRequest request, User user);

    @Mapping(target = "manitoId", source = "id")
    @Mapping(target = "type", expression = "java(product.getType().getName())")
    @Mapping(target = "category", expression = "java(product.getCategory().name())")
    ManitoCreateResponse toManitoCreateResponse(Product product);
}
