package ehacks._6.server.config;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestTemplate;

/**
 * Base class for integration tests.
 * Provides common setup and utilities for all integration tests.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public abstract class BaseIntegrationTest {

    @LocalServerPort
    protected int port;

    protected RestTemplate restTemplate = new RestTemplate();

    /**
     * Get the base URL for the test server
     */
    protected String getBaseUrl() {
        return "http://localhost:" + port;
    }

    /**
     * Get the API base URL
     */
    protected String getApiUrl() {
        return getBaseUrl() + "/api";
    }
}
