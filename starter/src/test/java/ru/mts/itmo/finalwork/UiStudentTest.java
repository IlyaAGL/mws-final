package ru.mts.itmo.finalwork;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Tag("assignment")
class UiStudentTest {
    @Test @Tag("ui") @Tag("smoke")
    void UI01_createAndCancelInBrowser() throws Exception {
        try (TestSupport t = new TestSupport()) {
            Page page = t.page();
            page.locator("#title").fill("Книга");
            page.locator("#quantity").fill("3");
            page.locator("#create button").click();
            page.waitForFunction("document.querySelector('#message').textContent === 'Заказ создан'");
            page.waitForFunction("document.querySelectorAll('#orders tr').length === 1");

            assertTrue(page.locator("#orders tr").innerText().contains("Книга"));
            assertTrue(page.locator("#orders tr").innerText().contains("2700"));
            assertTrue(page.locator("#orders tr").innerText().contains("NEW"));

            page.locator("#orders tr button").first().click();
            page.waitForFunction("document.querySelector('#details').textContent.includes('Книга')");
            assertTrue(page.locator("#details").innerText().contains("NEW"));

            page.locator("#orders tr button").nth(1).click();
            page.waitForFunction("document.querySelector('#orders tr')?.textContent.includes('CANCELLED')");
            page.waitForFunction("document.querySelector('#message').textContent === 'Заказ отменён'");
            assertTrue(page.locator("#orders tr").innerText().contains("CANCELLED"));
            assertEquals("Заказ отменён", page.locator("#message").innerText());
        }
    }

    @Test @Tag("ui")
    void UI02_showServerValidationError() throws Exception {
        try (TestSupport t = new TestSupport()) {
            Page page = t.page();
            page.locator("#title").fill("");
            Response response = page.waitForResponse(
                r -> r.url().endsWith("/api/orders") && r.request().method().equals("POST"),
                () -> page.locator("#create button").click());
            assertEquals(400, response.status());
            page.waitForFunction(
                "document.querySelector('#message').textContent.includes('Название: от 1 до 80 символов')");
            assertTrue(page.locator("#message").innerText().contains("Название: от 1 до 80 символов"));
            assertEquals(0, page.locator("#orders tr").count());
        }
    }
}
