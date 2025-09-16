package com.a306.osm.domain.user.mapper;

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
    @Mapping(target = "password", source = "encodedPassword")
    @Mapping(target = "schoolId", source = "schoolId")
    @Mapping(target = "provider", expression = "java(Provider.LOCAL)")
    @Mapping(target = "ssal", constant = "0")
    @Mapping(target = "accumulatedSsal", constant = "0")
    @Mapping(target = "quizStreak", constant = "0")
    @Mapping(target = "boolActive", constant = "true")
    @Mapping(target = "boolBlocked", constant = "false")
    User fromSignupRequest(UserSignupRequest request, Integer schoolId, String encodedPassword);

    @Mapping(source = "uuid", target = "userUuid")
    UserSignupResponse toUserSignupResponse(User user);

    UserSummaryResponse toUserSummaryResponse(User user);
}
