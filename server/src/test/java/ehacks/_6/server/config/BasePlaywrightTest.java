package ehacks._6.server.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;

/**
 * Base class for Playwright E2E tests.
 * Provides browser and page instances for testing.
 */
public abstract class BasePlaywrightTest {

    protected Playwright playwright;
    protected Browser browser;
    protected BrowserContext context;
    protected Page page;
    protected String baseUrl;

    @BeforeEach
    public void beforeEach() {
        playwright = Playwright.create();
        // Use chromium for consistent cross-platform testing
        browser = playwright.chromium().launch();
        context = browser.newContext();
        page = context.newPage();
        baseUrl = getBaseUrl();
    }

    @AfterEach
    public void afterEach() {
        if (page != null && !page.isClosed()) {
            page.close();
        }
        if (context != null) {
            context.close();
        }
        if (browser != null) {
            browser.close();
        }
        if (playwright != null) {
            playwright.close();
        }
    }

    /**
     * Get the base URL for E2E testing.
     * Override this method in subclasses to point to your running app.
     */
    protected String getBaseUrl() {
        return "http://localhost:4200"; // Default Angular dev server port
    }

    /**
     * Navigate to a path
     */
    protected void navigateTo(String path) {
        page.navigate(baseUrl + path);
    }

    /**
     * Wait for element to be visible
     */
    protected void waitForElement(String selector) {
        page.waitForSelector(selector);
    }

    /**
     * Click element by selector
     */
    protected void click(String selector) {
        page.click(selector);
    }

    /**
     * Fill input field
     */
    protected void fillInput(String selector, String text) {
        page.fill(selector, text);
    }

    /**
     * Get element text
     */
    protected String getText(String selector) {
        return page.textContent(selector);
    }
}
