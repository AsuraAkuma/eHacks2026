package ehacks._6.server.config;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Tests for TestUtils helper class
 */
@DisplayName("Test Utilities")
public class TestUtilsTest {

    @Nested
    @DisplayName("String Generation Tests")
    class StringGenerationTests {
        
        @Test
        @DisplayName("Should generate random string with correct length")
        public void testGenerateRandomString() {
            String result = TestUtils.generateRandomString(10);
            assertThat(result).hasSize(10);
            assertThat(result).matches("[a-zA-Z0-9]+");
        }

        @ParameterizedTest(name = "Should generate random string of length {0}")
        @ValueSource(ints = {5, 10, 20, 50})
        public void testGenerateRandomStringVariousLengths(int length) {
            String result = TestUtils.generateRandomString(length);
            assertThat(result).hasSize(length);
        }
    }

    @Nested
    @DisplayName("Email Generation and Validation Tests")
    class EmailTests {
        
        @Test
        @DisplayName("Should generate valid email")
        public void testGenerateRandomEmail() {
            String email = TestUtils.generateRandomEmail();
            assertThat(TestUtils.isValidEmail(email)).isTrue();
            assertThat(email).contains("@");
            assertThat(email).endsWith(".com");
        }

        @ParameterizedTest(name = "Should validate email: {0}")
        @ValueSource(strings = {
            "user@example.com",
            "test.user@test.co.uk",
            "valid+tag@domain.org"
        })
        public void testValidEmails(String email) {
            assertThat(TestUtils.isValidEmail(email)).isTrue();
        }

        @ParameterizedTest(name = "Should reject invalid email: {0}")
        @ValueSource(strings = {
            "invalid.email",
            "user@",
            "@example.com",
            "user name@example.com"
        })
        public void testInvalidEmails(String email) {
            assertThat(TestUtils.isValidEmail(email)).isFalse();
        }
    }

    @Nested
    @DisplayName("Password Validation Tests")
    class PasswordTests {
        
        @ParameterizedTest(name = "Should accept strong password: {0}")
        @ValueSource(strings = {
            "StrongPass123",
            "MyPassword@2024",
            "SecurePass99"
        })
        public void testStrongPasswords(String password) {
            assertThat(TestUtils.isStrongPassword(password)).isTrue();
        }

        @ParameterizedTest(name = "Should reject weak password: {0}")
        @ValueSource(strings = {
            "weak",
            "12345678",
            "abcdefgh",
            "NoDigits"
        })
        public void testWeakPasswords(String password) {
            assertThat(TestUtils.isStrongPassword(password)).isFalse();
        }

        @Test
        @DisplayName("Should reject null password")
        public void testNullPassword() {
            assertThat(TestUtils.isStrongPassword(null)).isFalse();
        }
    }

    @Nested
    @DisplayName("Number Generation Tests")
    class NumberTests {
        
        @Test
        @DisplayName("Should generate random number in range")
        public void testGenerateRandomNumber() {
            int result = TestUtils.generateRandomNumber(1, 10);
            assertThat(result).isBetween(1, 10);
        }

        @Test
        @DisplayName("Should generate random number multiple times")
        public void testGenerateRandomNumberMultipleTimes() {
            for (int i = 0; i < 100; i++) {
                int result = TestUtils.generateRandomNumber(0, 100);
                assertThat(result).isBetween(0, 100);
            }
        }
    }
}
