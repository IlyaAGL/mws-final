package ru.mts.itmo.finalwork;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

@Tag("assignment")
class ApiStudentTest {
    @Test @Tag("api")
    void API01_createOrderOverHttp() throws Exception {
        try (TestSupport t = new TestSupport()) {
            HttpResponse<String> created = t.request("POST", "/api/orders", "alice",
                "{\"title\":\"  Книга  \",\"quantity\":3}");
            assertEquals(201, created.statusCode());
            JsonNode order = App.JSON.readTree(created.body());
            String id = order.path("id").asText();
            assertDoesNotThrow(() -> java.util.UUID.fromString(id));
            assertEquals("alice", order.path("owner").asText());
            assertEquals("Книга", order.path("title").asText());
            assertEquals(3, order.path("quantity").asInt());
            assertEquals(2700, order.path("totalRub").asInt());
            assertEquals("NEW", order.path("status").asText());

            HttpResponse<String> read = t.request("GET", "/api/orders/" + id, "alice", null);
            assertEquals(200, read.statusCode());
            assertEquals(order, App.JSON.readTree(read.body()));
        }
    }

    @Test @Tag("api")
    void API02_invalidQuantityIsRejected() throws Exception {
        try (TestSupport t = new TestSupport()) {
            HttpResponse<String> response = t.request("POST", "/api/orders", "alice",
                "{\"title\":\"Книга\",\"quantity\":6}");
            assertEquals(400, response.statusCode());
            assertEquals("VALIDATION", App.JSON.readTree(response.body()).path("code").asText());

            HttpResponse<String> list = t.request("GET", "/api/orders", "alice", null);
            assertEquals(200, list.statusCode());
            assertEquals(0, App.JSON.readTree(list.body()).size());
        }
    }

    @Test @Tag("api") @Tag("smoke")
    void API03_anotherUserCannotRead() throws Exception {
        try (TestSupport t = new TestSupport()) {
            HttpResponse<String> created = t.request("POST", "/api/orders", "alice",
                "{\"title\":\"Секретная книга\",\"quantity\":1}");
            assertEquals(201, created.statusCode());
            String id = App.JSON.readTree(created.body()).path("id").asText();

            HttpResponse<String> response = t.request("GET", "/api/orders/" + id, "bob", null);
            assertEquals(403, response.statusCode());
            JsonNode error = App.JSON.readTree(response.body());
            assertEquals("FORBIDDEN", error.path("code").asText());
            assertFalse(response.body().contains("Секретная книга"));
            assertFalse(response.body().contains(id));
            assertFalse(error.has("owner"));
            assertFalse(error.has("totalRub"));
        }
    }
}
