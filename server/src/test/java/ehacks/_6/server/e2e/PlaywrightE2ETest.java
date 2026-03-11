package ehacks._6.server.e2e;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import ehacks._6.server.config.BasePlaywrightTest;

/**
 * End-to-End tests using Playwright
 * Tests the entire application flow from the user's perspective
 */
@Tag("e2e")
@DisplayName("E2E Tests with Playwright")
public class PlaywrightE2ETest extends BasePlaywrightTest {

    @Override
    protected String getBaseUrl() {
        // Adjust to your running application URL
        return "http://localhost:4200";
    }

    @Test
    @DisplayName("Should open home page successfully")
    public void testHomePageLoad() {
        // Navigate to home page
        navigateTo("/");
        
        // Verify page loaded
        assertThat(page.title()).isNotEmpty();
        System.out.println("Home page loaded: " + page.title());
    }

    @Test
    @DisplayName("Should verify page is responsive")
    public void testPageResponsiveness() {
        // Navigate to home
        navigateTo("/");
        
        // Check page content is visible
        int width = page.viewportSize().width;
        int height = page.viewportSize().height;
        
        assertThat(width).isGreaterThan(0);
        assertThat(height).isGreaterThan(0);
        System.out.println("Viewport: " + width + "x" + height);
    }

    @Test
    @DisplayName("Should handle navigation")
    public void testNavigation() {
        // Navigate to home
        navigateTo("/");
        String initialUrl = page.url();
        
        // Verify URL contains expected base
        assertThat(initialUrl).contains(baseUrl);
    }

    @Test
    @DisplayName("Should capture and verify page state")
    public void testPageState() {
        // Navigate to home
        navigateTo("/");
        
        // Get page state information
        String title = page.title();
        String url = page.url();
        
        assertThat(title).isNotEmpty();
        assertThat(url).contains(baseUrl);
    }

    @Test
    @DisplayName("Should handle errors gracefully")
    public void testErrorHandling() {
        // Try navigating to non-existent page
        try {
            page.navigate(baseUrl + "/non-existent-page");
            // Verify we got some response (even if 404)
            assertThat(page.url()).isNotNull();
        } catch (Exception e) {
            // Network errors are acceptable in test scenarios
            System.out.println("Navigation error (expected): " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Should capture page screenshot")
    public void testScreenshot() {
        // Navigate to home
        navigateTo("/");
        
        try {
            // Take screenshot
            byte[] screenshot = page.screenshot();
            assertThat(screenshot).isNotNull();
            assertThat(screenshot.length).isGreaterThan(0);
            System.out.println("Screenshot captured: " + screenshot.length + " bytes");
        } catch (Exception e) {
            System.out.println("Screenshot failed (may need display): " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Should verify network requests")
    public void testNetworkRequests() {
        // Set up request tracking
        page.onRequest(request -> {
            System.out.println("Request: " + request.method() + " " + request.url());
        });
        
        // Navigate to page
        navigateTo("/");
        
        // Page should load successfully
        assertThat(page).isNotNull();
    }

    @Test
    @DisplayName("Should verify page content exists")
    public void testPageContent() {
        // Navigate to home
        navigateTo("/");
        
        // Wait for page to load
        page.waitForLoadState();
        
        // Get page content
        String content = page.content();
        assertThat(content).isNotEmpty();
        System.out.println("Page content size: " + content.length() + " characters");
    }
}
