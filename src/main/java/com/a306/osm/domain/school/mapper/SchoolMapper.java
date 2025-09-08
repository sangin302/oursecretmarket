package com.a306.osm.domain.school.mapper;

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
    @Mapping(source = "boolMiddle", target = "level", expression = "java(school.isBoolMiddle() ? \"MIDDLE\" : \"HIGH\")")
    SchoolResponse toSchoolResponse(School school);

    List<SchoolResponse> toSchoolResponseList(List<School> schools);
}
