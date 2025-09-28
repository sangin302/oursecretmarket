package com.a306.osm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
        "jwt.secret=dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3Itb3NtLWFwcGxpY2F0aW9uLXRlc3RzCg==",
        "spring.security.oauth2.client.registration.kakao.redirect-uri=api/auth/sign-in/kakao",
        "oauth2.signup-redirect-uri=oauth/redirect",
        "oauth2.error-redirect-uri=oauth/redirect"
})
class OsmApplicationTests {
    @Test
    void contextLoads() {
    }
}
