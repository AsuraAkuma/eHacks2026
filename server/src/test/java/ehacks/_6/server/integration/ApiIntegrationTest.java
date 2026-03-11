package ehacks._6.server.integration;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import ehacks._6.server.dto.BaseResponse;

/**
 * Integration tests for API response handling
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("API Integration Tests")
public class ApiIntegrationTest {

    @Test
    @DisplayName("Should create valid response")
    public void testResponseStructure() {
        BaseResponse response = new BaseResponse();
        response.setSuccess(true);
        response.setMessage("Test message");
        
        assertThat(response).isNotNull();
        assertThat(response.getSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Test message");
    }

    @Test
    @DisplayName("Should support error responses")
    public void testErrorResponseHandling() {
        BaseResponse errorResponse = new BaseResponse();
        errorResponse.setSuccess(false);
        errorResponse.setMessage("An error occurred");
        
        assertThat(errorResponse.getSuccess()).isFalse();
        assertThat(errorResponse.getMessage()).contains("error");
    }

    @Test
    @DisplayName("Should handle response data")
    public void testResponseWithData() {
        BaseResponse response = new BaseResponse();
        response.setSuccess(true);
        response.setMessage("Success");
        response.setData("test-data");
        
        assertThat(response.getSuccess()).isTrue();
        assertThat(response.getData()).isEqualTo("test-data");
    }
}
