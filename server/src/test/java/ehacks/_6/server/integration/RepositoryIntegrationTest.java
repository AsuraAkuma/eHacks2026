package ehacks._6.server.integration;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import ehacks._6.server.config.TestUtils;

/**
 * Repository/Data Layer Integration tests
 * Tests database and data handling
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Repository Integration Tests")
public class RepositoryIntegrationTest {

    @Nested
    @DisplayName("Data Validation Tests")
    public class DataValidationTests {

        @Test
        @DisplayName("Should validate test utils for data generation")
        public void testDataGeneration() {
            String email = TestUtils.generateRandomEmail();
            assertThat(email).contains("@");
            assertThat(TestUtils.isValidEmail(email)).isTrue();
        }

        @Test
        @DisplayName("Should generate unique emails")
        public void testUniqueEmailGeneration() {
            String email1 = TestUtils.generateRandomEmail();
            String email2 = TestUtils.generateRandomEmail();
            String email3 = TestUtils.generateRandomEmail();

            assertThat(email1).isNotEqualTo(email2);
            assertThat(email2).isNotEqualTo(email3);
            assertThat(email1).isNotEqualTo(email3);
        }

        @Test
        @DisplayName("Should validate password requirements")
        public void testPasswordValidation() {
            assertThat(TestUtils.isStrongPassword("StrongPass123")).isTrue();
            assertThat(TestUtils.isStrongPassword("weak")).isFalse();
            assertThat(TestUtils.isStrongPassword("12345678")).isFalse();
        }

        @ParameterizedTest(name = "Should validate email: {0}")
        @ValueSource(strings = {"user@example.com", "test@test.org"})
        public void testValidEmails(String email) {
            assertThat(TestUtils.isValidEmail(email)).isTrue();
        }
    }

    @Nested
    @DisplayName("Random Data Generation Tests")
    public class DataGenerationTests {

        @Test
        @DisplayName("Should generate random string with correct length")
        public void testGenerateRandomString() {
            String result = TestUtils.generateRandomString(10);
            assertThat(result).hasSize(10);
            assertThat(result).matches("[a-zA-Z0-9]+");
        }

        @Test
        @DisplayName("Should generate random number in range")
        public void testGenerateRandomNumber() {
            int result = TestUtils.generateRandomNumber(1, 10);
            assertThat(result).isBetween(1, 10);
        }
    }
}
