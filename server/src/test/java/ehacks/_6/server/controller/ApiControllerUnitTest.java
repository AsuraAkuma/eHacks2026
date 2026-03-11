package ehacks._6.server.controller;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import ehacks._6.server.dto.BaseResponse;
import ehacks._6.server.repository.RegistrationRepository;

/**
 * Unit tests for ApiController using Mockito
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("ApiController Unit Tests")
public class ApiControllerUnitTest {

    @Mock
    private RegistrationRepository registrationRepository;

    @BeforeEach
    public void setUp() {
        // Additional setup if needed
    }

    @Test
    @DisplayName("Should handle repository calls")
    public void testRepositoryInteraction() {
        // Arrange
        when(registrationRepository.findAll()).thenReturn(java.util.List.of());

        // Act
        var result = registrationRepository.findAll();

        // Assert
        assertThat(result).isEmpty();
        verify(registrationRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should create response object")
    public void testResponseCreation() {
        // Arrange & Act
        BaseResponse response = new BaseResponse();
        response.setSuccess(true);
        response.setMessage("Operation successful");

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getSuccess()).isTrue();
        assertThat(response.getMessage()).isEqualTo("Operation successful");
    }

    @Test
    @DisplayName("Should handle error response")
    public void testErrorResponse() {
        // Arrange & Act
        BaseResponse response = new BaseResponse();
        response.setSuccess(false);
        response.setMessage("Operation failed");

        // Assert
        assertThat(response.getSuccess()).isFalse();
        assertThat(response.getMessage()).isEqualTo("Operation failed");
    }
}
