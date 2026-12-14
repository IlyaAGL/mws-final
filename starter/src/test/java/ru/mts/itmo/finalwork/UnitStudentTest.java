package ru.mts.itmo.finalwork;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("assignment")
class UnitStudentTest {
    @Test @Tag("unit")
    void UT01_oneItemPrice() {
        assertEquals(1000, OrderService.totalRub(1));
    }

    @Test @Tag("unit") @Tag("smoke")
    void UT02_discountBoundary() {
        assertEquals(2000, OrderService.totalRub(2));
        assertEquals(2700, OrderService.totalRub(3));
    }

    @Test @Tag("unit")
    void UT03_invalidQuantityDoesNotWrite() {
        OrderRepository repository = mock(OrderRepository.class);
        OrderService service = new OrderService(repository);

        assertThrows(IllegalArgumentException.class,
            () -> service.create("alice", "Книга", 0));
        verifyNoInteractions(repository);
    }
}
