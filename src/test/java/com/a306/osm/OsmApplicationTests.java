package com.a306.osm;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "jwt.secret=dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3Itb3NtLWFwcGxpY2F0aW9uLXRlc3RzCg=="
})
class OsmApplicationTests {

    @Test
    void contextLoads() {
    }
}
