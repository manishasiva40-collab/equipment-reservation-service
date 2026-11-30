
package com.equipment.model;

import java.time.LocalDate;
import java.util.UUID;

public record Reservation(
        String reservationId,
        String itemId,
        String customer,
        LocalDate startDate,
        LocalDate endDate,
        int quantity,
        Status status) {

    public enum Status {
        ACTIVE,
        CANCELLED
    }

    public Reservation {
        if (reservationId == null || reservationId.isBlank()
                || itemId == null || itemId.isBlank()
                || customer == null || customer.isBlank()) {
            throw new IllegalArgumentException(
                    "Required reservation field is missing");
        }

        if (startDate == null || endDate == null
                || !startDate.isBefore(endDate)) {
            throw new IllegalArgumentException(
                    "End date must be after start date");
        }

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive");
        }

        if (status == null) {
            throw new IllegalArgumentException(
                    "Status is required");
        }
    }

    public static Reservation create(
            String item,
            String customer,
            LocalDate start,
            LocalDate end,
            int quantity) {

        return new Reservation(
                UUID.randomUUID().toString(),
                item,
                customer,
                start,
                end,
                quantity,
                Status.ACTIVE);
    }

    public Reservation cancel() {
        if (status == Status.CANCELLED) {
            throw new IllegalStateException(
                    "Reservation already cancelled");
        }

        return new Reservation(
                reservationId,
                itemId,
                customer,
                startDate,
                endDate,
                quantity,
                Status.CANCELLED);
    }

    public boolean overlaps(LocalDate start, LocalDate end) {
        return startDate.isBefore(end)
                && start.isBefore(endDate);
    }
}
