
package com.equipment.service;

import com.equipment.model.*;
import com.equipment.repository.*;

import org.junit.jupiter.api.*;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    InMemoryItems items;
    InMemoryReservations reservations;
    ReservationService service;

    @BeforeEach
    void setup() {

        items = new InMemoryItems();
        reservations = new InMemoryReservations();

        service = new ReservationService(
                items, reservations);
    }

    @Test
    void acceptsValidReservation() {

        assertEquals(
                Reservation.Status.ACTIVE,
                service.reserve(
                        "CAM-001",
                        "Asha",
                        d("2026-12-01"),
                        d("2026-12-03"),
                        2).status());
    }

    @Test
    void rejectsOverbooking() {

        service.reserve(
                "CAM-001", "A",
                d("2026-12-01"),
                d("2026-12-04"), 2);

        assertThrows(
                IllegalStateException.class,
                () -> service.reserve(
                        "CAM-001", "B",
                        d("2026-12-02"),
                        d("2026-12-05"), 2));
    }

    @Test
    void allowsTouchingBoundaries() {

        service.reserve(
                "CAM-001", "A",
                d("2026-12-01"),
                d("2026-12-03"), 3);

        assertDoesNotThrow(() ->
                service.reserve(
                        "CAM-001", "B",
                        d("2026-12-03"),
                        d("2026-12-05"), 3));
    }

    @Test
    void rejectsUnknownItem() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.reserve(
                        "NOPE", "A",
                        d("2026-12-01"),
                        d("2026-12-02"), 1));
    }

    @Test
    void rejectsInvalidDates() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.reserve(
                        "CAM-001", "A",
                        d("2026-12-03"),
                        d("2026-12-03"), 1));
    }

    @Test
    void rejectsZeroQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.reserve(
                        "CAM-001", "A",
                        d("2026-12-01"),
                        d("2026-12-02"), 0));
    }

    @Test
    void cancellationRestoresCapacity() {

        Reservation r = service.reserve(
                "CAM-001", "A",
                d("2026-12-01"),
                d("2026-12-02"), 3);

        service.cancel(r.reservationId());

        assertDoesNotThrow(() ->
                service.reserve(
                        "CAM-001", "B",
                        d("2026-12-01"),
                        d("2026-12-02"), 3));
    }

    @Test
    void rejectsDuplicateCancel() {

        Reservation r = service.reserve(
                "CAM-001", "A",
                d("2026-12-01"),
                d("2026-12-02"), 1);

        service.cancel(r.reservationId());

        assertThrows(
                IllegalStateException.class,
                () -> service.cancel(r.reservationId()));
    }

    @Test
    void rejectsUnknownCancel() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.cancel("missing"));
    }

    @Test
    void rejectsQuantityAboveCapacity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> service.reserve(
                        "CAM-001", "A",
                        d("2026-12-01"),
                        d("2026-12-02"), 4));
    }

    LocalDate d(String date) {
        return LocalDate.parse(date);
    }

    static class InMemoryItems implements ItemRepository {

        List<Item> data = List.of(
                new Item("CAM-001", "Camera", 3));

        public List<Item> findAll() {
            return data;
        }

        public Optional<Item> findById(String id) {
            return data.stream()
                    .filter(i -> i.itemId().equals(id))
                    .findFirst();
        }
    }

    static class InMemoryReservations
            implements ReservationRepository {

        Map<String, Reservation> data =
                new LinkedHashMap<>();

        public List<Reservation> findAll() {
            return List.copyOf(data.values());
        }

        public Optional<Reservation> findById(String id) {
            return Optional.ofNullable(data.get(id));
        }

        public void save(Reservation r) {
            data.put(r.reservationId(), r);
        }
    }
}
