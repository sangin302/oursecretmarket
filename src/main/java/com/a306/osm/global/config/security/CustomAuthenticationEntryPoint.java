package com.a306.osm.global.config.security;

import com.a306.osm.global.constants.ErrorCode;
import com.a306.osm.global.utils.ErrorResponseUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        // 401 Unauthorized 응답
        ErrorResponseUtils.sendErrorResponse(response, ErrorCode.UNAUTHORIZED);
    }
}
