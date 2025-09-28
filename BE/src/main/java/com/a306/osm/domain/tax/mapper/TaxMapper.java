package com.a306.osm.domain.tax.mapper;

import com.a306.osm.domain.tax.dto.response.TaxHistoryResponse;
import com.a306.osm.domain.tax.dto.response.TaxRecordResponse;
import com.a306.osm.domain.tax.entity.Tax;
import com.a306.osm.domain.user.repository.UserRepository;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.Page;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {UserRepository.class}
)
public interface TaxMapper {
    TaxMapper INSTANCE = Mappers.getMapper(TaxMapper.class);

    TaxRecordResponse toTaxRecordResponse(Tax tax);

    List<TaxRecordResponse> toTaxRecordResponseList(List<Tax> taxes);

    @Mapping(target = "taxes", source = "page.content")
    @Mapping(target = "pagination", expression = "java(toPaginationInfo(page, currentPage))")
    TaxHistoryResponse toTaxHistoryResponse(Page<Tax> page, int currentPage);

    default TaxHistoryResponse.PaginationInfo toPaginationInfo(Page<Tax> page, int currentPage) {
        return new TaxHistoryResponse.PaginationInfo(
                currentPage,
                page.getNumberOfElements(),
                page.getTotalElements(),
                page.hasNext()
        );
    }
}
