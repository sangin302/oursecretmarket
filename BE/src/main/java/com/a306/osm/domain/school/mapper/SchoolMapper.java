package com.a306.osm.domain.school.mapper;

import com.a306.osm.domain.school.dto.response.SchoolRankResponse;
import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.dto.response.SchoolResponse;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface SchoolMapper {

    @Mapping(source = "id", target = "schoolId")
    @Mapping(target = "level", expression = "java(school.isBoolMiddle() ? \"MIDDLE\" : \"HIGH\")")
    SchoolResponse toSchoolResponse(School school);

    List<SchoolResponse> toSchoolResponseList(List<School> schools);

    /**
     * School 엔티티를 SchoolRankItem으로 변환합니다.
     *
     * @param school 학교 엔티티
     * @return SchoolRankItem
     */
    @Mapping(source = "id", target = "schoolId")
    SchoolRankResponse.SchoolRankItem toSchoolRankItem(School school);

    /**
     * School 엔티티 리스트를 SchoolRankResponse로 변환합니다.
     *
     * @param schools 학교 엔티티 리스트
     * @return SchoolRankResponse
     */
    default SchoolRankResponse toSchoolRankResponse(List<School> schools) {
        List<SchoolRankResponse.SchoolRankItem> items = schools.stream()
                .map(this::toSchoolRankItem)
                .toList();
        return new SchoolRankResponse(items);
    }
}
