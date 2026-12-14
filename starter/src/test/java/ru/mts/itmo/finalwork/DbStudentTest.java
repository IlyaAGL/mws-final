package ru.mts.itmo.finalwork;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Tag("assignment")
class DbStudentTest {
    @Test @Tag("db")
    void DB01_savedOrderHasExpectedColumns() throws Exception {
        try (TestSupport t = new TestSupport()) {
            Order order = new OrderService(t.app.database()).create("alice", "  Книга  ", 3);
            try (Connection connection = t.app.database().connection();
                 PreparedStatement statement = connection.prepareStatement(
                     "SELECT owner,title,quantity,total_rub,status FROM orders WHERE id=?")) {
                statement.setString(1, order.id());
                try (ResultSet rows = statement.executeQuery()) {
                    assertTrue(rows.next());
                    assertEquals("alice", rows.getString("owner"));
                    assertEquals("Книга", rows.getString("title"));
                    assertEquals(3, rows.getInt("quantity"));
                    assertEquals(2700, rows.getInt("total_rub"));
                    assertEquals("NEW", rows.getString("status"));
                    assertFalse(rows.next());
                }
            }
        }
    }

    @Test @Tag("db")
    void DB02_databaseRejectsInvalidQuantity() throws Exception {
        try (TestSupport t = new TestSupport()) {
            String id = UUID.randomUUID().toString();
            try (Connection connection = t.app.database().connection();
                 PreparedStatement insert = connection.prepareStatement(
                     "INSERT INTO orders(id,owner,title,quantity,total_rub,status) VALUES(?,?,?,?,?,?)")) {
                insert.setString(1, id);
                insert.setString(2, "alice");
                insert.setString(3, "Книга");
                insert.setInt(4, 0);
                insert.setInt(5, 1000);
                insert.setString(6, "NEW");
                SQLException error = assertThrows(SQLException.class, insert::executeUpdate);
                assertEquals("23513", error.getSQLState());
            }
            try (Connection connection = t.app.database().connection();
                 PreparedStatement select = connection.prepareStatement(
                     "SELECT count(*) FROM orders WHERE id=?")) {
                select.setString(1, id);
                try (ResultSet rows = select.executeQuery()) {
                    assertTrue(rows.next());
                    assertEquals(0, rows.getInt(1));
                }
            }
        }
    }
}
