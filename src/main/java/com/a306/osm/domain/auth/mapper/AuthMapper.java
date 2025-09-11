package com.a306.osm.domain.auth.mapper;

import com.a306.osm.domain.auth.dto.response.SignInResponse;
import com.a306.osm.domain.auth.dto.response.TokenRefreshResponse;
import com.a306.osm.domain.auth.jwt.Jwt;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface AuthMapper {

    SignInResponse toSignInResponse(Jwt jwt);

    TokenRefreshResponse toTokenRefreshResponse(Jwt jwt);
}
