package com.yourcompany.framework.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitForSelectorState;
import com.yourcompany.framework.config.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * BasePage provides a set of reusable, high-level Playwright actions shared
 * across all Page Object Model classes.
 *
 * <p>All page classes must extend this class and call {@code super(page)} from
 * their constructor.
 */
public abstract class BasePage {

    /** Playwright Page instance for the current thread. */
    protected final Page page;

    /** Logger scoped to the concrete subclass. */
    protected final Logger log = LoggerFactory.getLogger(getClass());

    /** Default element-wait timeout sourced from config. */
    protected final int defaultTimeout;

    // ── Constructor ────────────────────────────────────────────────────────

    /**
     * @param page the Playwright {@link Page} for the current browser context
     */
    protected BasePage(Page page) {
        this.page = page;
        this.defaultTimeout = ConfigReader.getInstance().getTimeout();
    }

    // ── Navigation ─────────────────────────────────────────────────────────

    /**
     * Navigates the browser to the given absolute URL.
     *
     * @param url the URL to open
     */
    public void navigateTo(String url) {
        log.info("Navigating to: {}", url);
        page.navigate(url);
    }

    /**
     * Returns the current browser URL.
     *
     * @return URL string
     */
    public String getCurrentUrl() {
        return page.url();
    }

    /**
     * Returns the current page {@code <title>}.
     *
     * @return title string
     */
    public String getTitle() {
        return page.title();
    }

    // ── Interaction ────────────────────────────────────────────────────────

    /**
     * Clicks the first element that matches {@code selector}.
     *
     * @param selector CSS or XPath selector
     */
    public void click(String selector) {
        log.debug("Clicking: {}", selector);
        page.locator(selector).click();
    }

    /**
     * Fills a text input identified by {@code selector} with {@code value},
     * replacing any existing content.
     *
     * @param selector CSS or XPath selector
     * @param value    text to type
     */
    public void fill(String selector, String value) {
        log.debug("Filling '{}' → {}", value, selector);
        page.locator(selector).fill(value);
    }

    /**
     * Clears the input field first, then fills it with {@code value}.
     * Use when {@link #fill} leaves stale characters behind.
     *
     * @param selector CSS or XPath selector
     * @param value    text to type after clearing
     */
    public void clearAndFill(String selector, String value) {
        log.debug("Clear+fill '{}' → {}", value, selector);
        Locator locator = page.locator(selector);
        locator.clear();
        locator.fill(value);
    }

    /**
     * Selects a {@code <select>} option whose visible label matches {@code label}.
     *
     * @param selector CSS or XPath selector of the {@code <select>} element
     * @param label    visible option text to select
     */
    public void selectDropdown(String selector, String label) {
        log.debug("Selecting '{}' from dropdown: {}", label, selector);
        page.locator(selector).selectOption(new SelectOption().setLabel(label));
    }

    // ── Assertions / Queries ───────────────────────────────────────────────

    /**
     * Returns the visible inner text of the element matching {@code selector}.
     *
     * @param selector CSS or XPath selector
     * @return inner text string
     */
    public String getText(String selector) {
        log.debug("Getting text from: {}", selector);
        return page.locator(selector).innerText();
    }

    /**
     * Returns {@code true} when the element matching {@code selector} is visible.
     *
     * @param selector CSS or XPath selector
     * @return {@code true} if element is currently visible
     */
    public boolean isVisible(String selector) {
        log.debug("Checking visibility of: {}", selector);
        return page.locator(selector).isVisible();
    }

    /**
     * Returns the value of an HTML attribute on the first matching element.
     *
     * @param selector  CSS or XPath selector
     * @param attribute attribute name (e.g. {@code "href"}, {@code "class"})
     * @return attribute value, or {@code null} if the attribute is absent
     */
    public String getAttribute(String selector, String attribute) {
        return page.locator(selector).getAttribute(attribute);
    }

    // ── Waits ──────────────────────────────────────────────────────────────

    /**
     * Waits for the element matching {@code selector} to become visible,
     * using the configured default timeout.
     *
     * @param selector CSS or XPath selector
     */
    public void waitForElement(String selector) {
        log.debug("Waiting for element ({}ms): {}", defaultTimeout, selector);
        page.locator(selector).waitFor(
            new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(defaultTimeout)
        );
    }

    /**
     * Waits for the element matching {@code selector} to become visible,
     * using a custom timeout.
     *
     * @param selector      CSS or XPath selector
     * @param timeoutMillis maximum wait time in milliseconds
     */
    public void waitForElement(String selector, int timeoutMillis) {
        log.debug("Waiting for element ({}ms): {}", timeoutMillis, selector);
        page.locator(selector).waitFor(
            new Locator.WaitForOptions()
                .setState(WaitForSelectorState.VISIBLE)
                .setTimeout(timeoutMillis)
        );
    }

    /**
     * Waits for the element matching {@code selector} to be hidden or removed
     * from the DOM.
     *
     * @param selector CSS or XPath selector
     */
    public void waitForElementToDisappear(String selector) {
        log.debug("Waiting for element to disappear: {}", selector);
        page.locator(selector).waitFor(
            new Locator.WaitForOptions()
                .setState(WaitForSelectorState.HIDDEN)
                .setTimeout(defaultTimeout)
        );
    }

    // ── Screenshot ─────────────────────────────────────────────────────────

    /**
     * Captures a full-page screenshot of the current page state.
     *
     * @return PNG image as a byte array
     */
    public byte[] takeScreenshot() {
        log.debug("Taking full-page screenshot");
        return page.screenshot(new Page.ScreenshotOptions().setFullPage(true));
    }
}
