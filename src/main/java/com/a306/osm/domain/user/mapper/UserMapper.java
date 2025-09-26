package com.a306.osm.domain.user.mapper;

import com.a306.osm.domain.school.entity.School;
import com.a306.osm.domain.user.dto.request.UserSignupRequest;
import com.a306.osm.domain.user.dto.response.UserSignupResponse;
import com.a306.osm.domain.user.dto.response.UserSummaryResponse;
import com.a306.osm.domain.user.entity.Provider;
import com.a306.osm.domain.user.entity.User;
import java.util.UUID;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        imports = {UUID.class, Provider.class},
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface UserMapper {

    @Mapping(target = "uuid", expression = "java(UUID.randomUUID())")
    @Mapping(source = "request.name", target = "name")
    @Mapping(target = "password", source = "encodedPassword")
    @Mapping(target = "school", source = "school")
    @Mapping(target = "provider", expression = "java(Provider.LOCAL)")
    @Mapping(target = "ssal", constant = "0")
    @Mapping(target = "accumulatedSsal", constant = "0")
    @Mapping(target = "quizStreak", constant = "0")
    @Mapping(target = "boolActive", constant = "true")
    @Mapping(target = "boolBlocked", constant = "false")
    User fromSignupRequest(UserSignupRequest request, School school, String encodedPassword);

    @Mapping(source = "uuid", target = "userUuid")
    UserSignupResponse toUserSignupResponse(User user);

    @Mapping(source = "id", target = "userId")
    @Mapping(source = "school.name", target = "schoolName")
    @Mapping(source = "school.city", target = "schoolCity")
    @Mapping(source = "school.studentsNum", target = "schoolStudentsNum")
    @Mapping(source = "school.totalTax", target = "schoolTotalTax")
    @Mapping(source = "taxBracket.displayName", target = "taxBracketName")
    UserSummaryResponse toUserSummaryResponse(User user);
}
